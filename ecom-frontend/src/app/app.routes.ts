import { Routes } from '@angular/router';
import { canActivateAuthRole } from './guards/auth.guard';

export const routes: Routes = [
  { path: '', pathMatch: 'full', redirectTo: 'orders' },
  {
    path: 'customers',
    canActivate: [canActivateAuthRole],
    data: { role: 'USER' },
    loadComponent: () => import('./components/customers/customers').then((m) => m.Customers),
  },
  {
    path: 'customers/new',
    canActivate: [canActivateAuthRole],
    data: { role: 'ADMIN' },
    loadComponent: () => import('./components/customer-form/customer-form').then((m) => m.CustomerForm),
  },
  {
    path: 'customers/edit/:id',
    canActivate: [canActivateAuthRole],
    data: { role: 'ADMIN' },
    loadComponent: () => import('./components/customer-form/customer-form').then((m) => m.CustomerForm),
  },
  {
    path: 'categories',
    canActivate: [canActivateAuthRole],
    data: { role: 'USER' },
    loadComponent: () => import('./components/categories/categories').then((m) => m.Categories),
  },
  {
    path: 'products',
    canActivate: [canActivateAuthRole],
    data: { role: 'USER' },
    loadComponent: () => import('./components/products/products').then((m) => m.Products),
  },
  {
    path: 'products/new',
    canActivate: [canActivateAuthRole],
    data: { role: 'ADMIN' },
    loadComponent: () => import('./components/product-form/product-form').then((m) => m.ProductForm),
  },
  {
    path: 'products/edit/:id',
    canActivate: [canActivateAuthRole],
    data: { role: 'ADMIN' },
    loadComponent: () => import('./components/product-form/product-form').then((m) => m.ProductForm),
  },
  {
    path: 'orders',
    canActivate: [canActivateAuthRole],
    data: { role: 'USER' },
    loadComponent: () => import('./components/orders/orders').then((m) => m.Orders),
  },
  {
    path: 'orders/new',
    canActivate: [canActivateAuthRole],
    data: { role: 'USER' },
    loadComponent: () => import('./components/order-form/order-form').then((m) => m.OrderForm),
  },
  {
    path: 'orders/:id',
    canActivate: [canActivateAuthRole],
    data: { role: 'USER' },
    loadComponent: () => import('./components/order-details/order-details').then((m) => m.OrderDetails),
  },
  {
    path: 'analytics',
    canActivate: [canActivateAuthRole],
    data: { role: 'USER' },
    loadComponent: () => import('./components/analytics/analytics').then((m) => m.Analytics),
  },
  { path: '**', redirectTo: '' },
];
