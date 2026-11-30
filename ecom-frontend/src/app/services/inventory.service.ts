import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../environments/environment';
import {
  Category,
  CategoryRequest,
  Product,
  ProductDetails,
  ProductRequest,
  ProductState,
} from '../models/inventory.model';

@Injectable({ providedIn: 'root' })
export class InventoryService {
  private readonly http = inject(HttpClient);
  private readonly commandUrl = `${environment.apiUrl}/commands`;
  private readonly queryUrl = `${environment.apiUrl}/query`;

  getCategories(): Observable<Category[]> {
    return this.http.get<Category[]>(`${this.queryUrl}/categories/all`);
  }

  createCategory(request: CategoryRequest): Observable<string> {
    return this.http.post(`${this.commandUrl}/categories/create`, request, { responseType: 'text' });
  }

  getProducts(): Observable<Product[]> {
    return this.http.get<Product[]>(`${this.queryUrl}/products/all`);
  }

  getProductsByCategory(categoryId: string): Observable<Product[]> {
    return this.http.get<Product[]>(`${this.queryUrl}/products/category/${encodeURIComponent(categoryId)}`);
  }

  getProduct(id: string): Observable<ProductDetails> {
    return this.http.get<ProductDetails>(`${this.queryUrl}/products/${encodeURIComponent(id)}`);
  }

  createProduct(request: ProductRequest): Observable<string> {
    return this.http.post(`${this.commandUrl}/products/create`, request, { responseType: 'text' });
  }

  updateProduct(id: string, request: Omit<ProductRequest, 'quantity'>): Observable<string> {
    return this.http.put(`${this.commandUrl}/products/update`, { productId: id, ...request }, { responseType: 'text' });
  }

  updateStock(id: string, quantity: number): Observable<string> {
    return this.http.put(`${this.commandUrl}/products/stock`, { productId: id, quantity }, { responseType: 'text' });
  }

  changeState(id: string, state: ProductState): Observable<string> {
    return this.http.put(`${this.commandUrl}/products/state`, { productId: id, state }, { responseType: 'text' });
  }
}
