import { DecimalPipe } from '@angular/common';
import { Component, OnInit, computed, inject, signal } from '@angular/core';
import { toSignal } from '@angular/core/rxjs-interop';
import { FormArray, FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router } from '@angular/router';
import { finalize, startWith } from 'rxjs';
import { Customer } from '../../models/customer.model';
import { Product } from '../../models/inventory.model';
import { CustomerService } from '../../services/customer.service';
import { InventoryService } from '../../services/inventory.service';
import { OrderService } from '../../services/order.service';

@Component({
  selector: 'app-order-form',
  imports: [ReactiveFormsModule, DecimalPipe],
  templateUrl: './order-form.html',
})
export class OrderForm implements OnInit {
  private readonly formBuilder = inject(FormBuilder);
  private readonly customerService = inject(CustomerService);
  private readonly inventoryService = inject(InventoryService);
  private readonly orderService = inject(OrderService);
  private readonly router = inject(Router);

  protected readonly customers = signal<Customer[]>([]);
  protected readonly products = signal<Product[]>([]);
  protected readonly loading = signal(false);
  protected readonly errorMessage = signal('');

  protected readonly form = this.formBuilder.nonNullable.group({
    customerId: ['', Validators.required],
    deliveryAddress: ['', Validators.required],
    deliveryDate: ['', Validators.required],
    lines: this.formBuilder.array([this.newLine()]),
  });

  private readonly formValue = toSignal(this.form.valueChanges.pipe(startWith(null)));

  protected readonly total = computed(() => {
    this.formValue();
    return this.lines.controls.reduce((sum, line) => {
      const product = this.products().find((p) => p.id === line.controls['productId'].value);
      if (!product) {
        return sum;
      }
      const quantity = Number(line.controls['quantity'].value) || 0;
      const discount = (Number(line.controls['discount'].value) || 0) / 100;
      return sum + quantity * product.price * (1 - discount);
    }, 0);
  });

  get lines(): FormArray<ReturnType<OrderForm['newLine']>> {
    return this.form.controls.lines as FormArray<ReturnType<OrderForm['newLine']>>;
  }

  ngOnInit() {
    this.customerService.getCustomers().subscribe({
      next: (data) => this.customers.set(data),
      error: () => this.errorMessage.set('Impossible de charger les clients.'),
    });
    this.inventoryService.getProducts().subscribe({
      next: (data) => this.products.set(data.filter((product) => product.state === 'AVAILABLE')),
      error: () => this.errorMessage.set('Impossible de charger les produits.'),
    });
  }

  protected newLine() {
    return this.formBuilder.nonNullable.group({
      productId: ['', Validators.required],
      quantity: [1, [Validators.required, Validators.min(1)]],
      discount: [0, [Validators.min(0), Validators.max(100)]],
    });
  }

  protected addLine() {
    this.lines.push(this.newLine());
  }

  protected removeLine(index: number) {
    if (this.lines.length > 1) {
      this.lines.removeAt(index);
    }
  }

  protected onSubmit() {
    if (this.form.invalid || this.loading()) {
      return;
    }
    this.loading.set(true);
    this.errorMessage.set('');
    const value = this.form.getRawValue();
    this.orderService
      .createOrder({
        customerId: value.customerId,
        deliveryAddress: value.deliveryAddress,
        deliveryDate: value.deliveryDate,
        lines: value.lines.map((line) => ({
          productId: line.productId,
          quantity: line.quantity,
          discount: line.discount / 100,
        })),
      })
      .pipe(finalize(() => this.loading.set(false)))
      .subscribe({
        next: () => setTimeout(() => this.router.navigateByUrl('/orders'), 500),
        error: (err) => this.errorMessage.set(err.error || 'Création de la commande impossible.'),
      });
  }

  protected cancel() {
    this.router.navigateByUrl('/orders');
  }
}
