import { DatePipe, DecimalPipe } from '@angular/common';
import { Component, OnInit, inject, signal } from '@angular/core';
import { Router } from '@angular/router';
import { finalize } from 'rxjs';
import { Order, OrderStatus } from '../../models/order.model';
import { OrderService } from '../../services/order.service';

@Component({
  selector: 'app-orders',
  imports: [DatePipe, DecimalPipe],
  templateUrl: './orders.html',
})
export class Orders implements OnInit {
  private readonly orderService = inject(OrderService);
  private readonly router = inject(Router);

  protected readonly orders = signal<Order[]>([]);
  protected readonly loading = signal(false);
  protected readonly errorMessage = signal('');

  ngOnInit() {
    this.loading.set(true);
    this.orderService
      .getOrders()
      .pipe(finalize(() => this.loading.set(false)))
      .subscribe({
        next: (data) => this.orders.set(data),
        error: () => this.errorMessage.set('Impossible de charger les commandes.'),
      });
  }

  protected newOrder() {
    this.router.navigateByUrl('/orders/new');
  }

  protected openOrder(order: Order) {
    this.router.navigateByUrl('/orders/' + order.id);
  }

  protected badgeClass(status: OrderStatus) {
    switch (status) {
      case 'CREATED':
        return 'bg-secondary';
      case 'ACTIVATED':
        return 'bg-primary';
      case 'IN_PREPARATION':
        return 'bg-info text-dark';
      case 'SHIPPED':
        return 'bg-warning text-dark';
      case 'DELIVERED':
        return 'bg-success';
      default:
        return 'bg-danger';
    }
  }
}
