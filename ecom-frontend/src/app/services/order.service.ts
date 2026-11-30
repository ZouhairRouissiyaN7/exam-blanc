import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../environments/environment';
import { DomainEvent, Order, OrderRequest, OrderStatus } from '../models/order.model';

@Injectable({ providedIn: 'root' })
export class OrderService {
  private readonly http = inject(HttpClient);
  private readonly commandUrl = `${environment.apiUrl}/commands/orders`;
  private readonly queryUrl = `${environment.apiUrl}/query/orders`;

  getOrders(): Observable<Order[]> {
    return this.http.get<Order[]>(`${this.queryUrl}/all`);
  }

  getOrder(id: string): Observable<Order> {
    return this.http.get<Order>(`${this.queryUrl}/${encodeURIComponent(id)}`);
  }

  getEvents(id: string): Observable<DomainEvent[]> {
    return this.http.get<DomainEvent[]>(`${this.commandUrl}/events/${encodeURIComponent(id)}`);
  }

  createOrder(request: OrderRequest): Observable<string> {
    return this.http.post(`${this.commandUrl}/create`, request, { responseType: 'text' });
  }

  changeStatus(orderId: string, status: OrderStatus): Observable<string> {
    return this.http.put(`${this.commandUrl}/status`, { orderId, status }, { responseType: 'text' });
  }
}
