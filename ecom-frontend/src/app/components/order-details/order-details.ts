import { DatePipe, DecimalPipe, JsonPipe } from '@angular/common';
import { Component, OnInit, computed, inject, signal } from '@angular/core';
import { ActivatedRoute, Router } from '@angular/router';
import { Customer } from '../../models/customer.model';
import { Product } from '../../models/inventory.model';
import { DomainEvent, NEXT_STATUSES, Order, OrderStatus } from '../../models/order.model';
import { AuthService } from '../../services/auth.service';
import { CustomerService } from '../../services/customer.service';
import { InventoryService } from '../../services/inventory.service';
import { OrderService } from '../../services/order.service';

@Component({
  selector: 'app-order-details',
  imports: [DatePipe, DecimalPipe, JsonPipe],
  templateUrl: './order-details.html',
})
export class OrderDetails implements OnInit {
  private readonly orderService = inject(OrderService);
  private readonly customerService = inject(CustomerService);
  private readonly inventoryService = inject(InventoryService);
  private readonly route = inject(ActivatedRoute);
  private readonly router = inject(Router);

  private readonly orderId = this.route.snapshot.paramMap.get('id') ?? '';

  protected readonly isAdmin = inject(AuthService).isAdmin;
  protected readonly order = signal<Order | null>(null);
  protected readonly customer = signal<Customer | null>(null);
  protected readonly products = signal<Product[]>([]);
  protected readonly events = signal<DomainEvent[]>([]);
  protected readonly errorMessage = signal('');

  protected readonly nextStatuses = computed<OrderStatus[]>(() => {
    const current = this.order();
    return current ? NEXT_STATUSES[current.status] : [];
  });

  ngOnInit() {
    this.loadOrder();
    this.inventoryService.getProducts().subscribe({
      next: (data) => this.products.set(data),
    });
    this.orderService.getEvents(this.orderId).subscribe({
      next: (data) => this.events.set(data),
    });
  }

  protected productName(productId: string) {
    return this.products().find((product) => product.id === productId)?.name ?? productId;
  }

  protected shortType(event: DomainEvent) {
    const type = event.payloadType ?? '';
    return type.substring(type.lastIndexOf('.') + 1) || 'Event';
  }

  protected changeStatus(status: OrderStatus) {
    this.errorMessage.set('');
    this.orderService.changeStatus(this.orderId, status).subscribe({
      next: () =>
        setTimeout(() => {
          this.loadOrder();
          this.orderService.getEvents(this.orderId).subscribe({ next: (data) => this.events.set(data) });
        }, 500),
      error: (err) => this.errorMessage.set(err.error || 'Changement de statut impossible.'),
    });
  }

  protected back() {
    this.router.navigateByUrl('/orders');
  }

  private loadOrder() {
    this.orderService.getOrder(this.orderId).subscribe({
      next: (order) => {
        this.order.set(order);
        this.customerService.getCustomer(order.customerId).subscribe({
          next: (customer) => this.customer.set(customer),
        });
      },
      error: () => this.errorMessage.set('Commande introuvable.'),
    });
  }
}
