import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../environments/environment';
import { Customer, CustomerRequest } from '../models/customer.model';

@Injectable({ providedIn: 'root' })
export class CustomerService {
  private readonly http = inject(HttpClient);
  private readonly commandUrl = `${environment.apiUrl}/commands/customers`;
  private readonly queryUrl = `${environment.apiUrl}/query/customers`;

  getCustomers(): Observable<Customer[]> {
    return this.http.get<Customer[]>(`${this.queryUrl}/all`);
  }

  getCustomer(id: string): Observable<Customer> {
    return this.http.get<Customer>(`${this.queryUrl}/${encodeURIComponent(id)}`);
  }

  createCustomer(request: CustomerRequest): Observable<string> {
    return this.http.post(`${this.commandUrl}/create`, request, { responseType: 'text' });
  }

  updateCustomer(id: string, request: CustomerRequest): Observable<string> {
    return this.http.put(`${this.commandUrl}/update`, { customerId: id, ...request }, { responseType: 'text' });
  }
}
