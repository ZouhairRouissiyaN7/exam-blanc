import { DecimalPipe } from '@angular/common';
import { Component, OnInit, inject, signal } from '@angular/core';
import { Router } from '@angular/router';
import { Category, PRODUCT_STATES, Product, ProductState } from '../../models/inventory.model';
import { AuthService } from '../../services/auth.service';
import { InventoryService } from '../../services/inventory.service';

@Component({
  selector: 'app-products',
  imports: [DecimalPipe],
  templateUrl: './products.html',
})
export class Products implements OnInit {
  private readonly inventoryService = inject(InventoryService);
  private readonly router = inject(Router);

  protected readonly isAdmin = inject(AuthService).isAdmin;
  protected readonly states = PRODUCT_STATES;
  protected readonly products = signal<Product[]>([]);
  protected readonly categories = signal<Category[]>([]);
  protected readonly loading = signal(false);
  protected readonly errorMessage = signal('');

  ngOnInit() {
    this.inventoryService.getCategories().subscribe({
      next: (data) => this.categories.set(data),
    });
    this.loadProducts('');
  }

  protected onCategoryChange(event: Event) {
    this.loadProducts((event.target as HTMLSelectElement).value);
  }

  protected newProduct() {
    this.router.navigateByUrl('/products/new');
  }

  protected editProduct(product: Product) {
    this.router.navigateByUrl('/products/edit/' + product.id);
  }

  protected changeState(product: Product, event: Event) {
    const state = (event.target as HTMLSelectElement).value as ProductState;
    this.inventoryService.changeState(product.id, state).subscribe({
      next: () => setTimeout(() => this.loadProducts(''), 500),
      error: (err) => {
        this.errorMessage.set(err.error || 'Changement d\'état impossible.');
        this.loadProducts('');
      },
    });
  }

  protected badgeClass(state: ProductState) {
    switch (state) {
      case 'AVAILABLE':
        return 'bg-success';
      case 'OUT_OF_STOCK':
        return 'bg-danger';
      case 'IN_PRODUCTION':
        return 'bg-info text-dark';
      default:
        return 'bg-secondary';
    }
  }

  private loadProducts(categoryId: string) {
    this.loading.set(true);
    this.errorMessage.set('');
    const request = categoryId
      ? this.inventoryService.getProductsByCategory(categoryId)
      : this.inventoryService.getProducts();
    request.subscribe({
      next: (data) => {
        this.products.set(data);
        this.loading.set(false);
      },
      error: () => {
        this.errorMessage.set('Impossible de charger les produits.');
        this.loading.set(false);
      },
    });
  }
}
