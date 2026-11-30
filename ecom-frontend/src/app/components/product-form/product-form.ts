import { Component, OnInit, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { ActivatedRoute, Router } from '@angular/router';
import { finalize, of, switchMap } from 'rxjs';
import { Category } from '../../models/inventory.model';
import { InventoryService } from '../../services/inventory.service';

@Component({
  selector: 'app-product-form',
  imports: [ReactiveFormsModule],
  templateUrl: './product-form.html',
})
export class ProductForm implements OnInit {
  private readonly formBuilder = inject(FormBuilder);
  private readonly inventoryService = inject(InventoryService);
  private readonly route = inject(ActivatedRoute);
  private readonly router = inject(Router);

  protected readonly productId = this.route.snapshot.paramMap.get('id');
  protected readonly categories = signal<Category[]>([]);
  protected readonly loading = signal(false);
  protected readonly errorMessage = signal('');
  private initialQuantity = 0;

  protected readonly form = this.formBuilder.nonNullable.group({
    name: ['', Validators.required],
    price: [0, [Validators.required, Validators.min(0.01)]],
    quantity: [0, [Validators.required, Validators.min(0)]],
    categoryId: ['', Validators.required],
  });

  ngOnInit() {
    this.inventoryService.getCategories().subscribe({
      next: (data) => this.categories.set(data),
      error: () => this.errorMessage.set('Impossible de charger les catégories.'),
    });
    if (this.productId) {
      this.inventoryService.getProduct(this.productId).subscribe({
        next: (product) => {
          this.initialQuantity = product.quantity;
          this.form.patchValue({
            name: product.name,
            price: product.price,
            quantity: product.quantity,
            categoryId: product.categoryId,
          });
        },
        error: () => this.errorMessage.set('Produit introuvable.'),
      });
    }
  }

  protected isInvalid(field: 'name' | 'price' | 'quantity' | 'categoryId') {
    const control = this.form.controls[field];
    return control.invalid && control.touched;
  }

  protected onSubmit() {
    if (this.form.invalid || this.loading()) {
      return;
    }
    this.loading.set(true);
    this.errorMessage.set('');
    const { name, price, quantity, categoryId } = this.form.getRawValue();
    const productId = this.productId;
    const action = productId
      ? this.inventoryService.updateProduct(productId, { name, price, categoryId }).pipe(
          switchMap((result) =>
            quantity !== this.initialQuantity
              ? this.inventoryService.updateStock(productId, quantity)
              : of(result),
          ),
        )
      : this.inventoryService.createProduct({ name, price, quantity, categoryId });
    action.pipe(finalize(() => this.loading.set(false))).subscribe({
      next: () => this.router.navigateByUrl('/products'),
      error: (err) => this.errorMessage.set(err.error || 'Enregistrement impossible.'),
    });
  }

  protected cancel() {
    this.router.navigateByUrl('/products');
  }
}
