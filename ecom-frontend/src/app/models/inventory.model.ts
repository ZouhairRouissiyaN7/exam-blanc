export type ProductState = 'AVAILABLE' | 'OUT_OF_STOCK' | 'IN_PRODUCTION' | 'ABANDONED';

export const PRODUCT_STATES: ProductState[] = ['AVAILABLE', 'OUT_OF_STOCK', 'IN_PRODUCTION', 'ABANDONED'];

export interface Category {
  id: string;
  name: string;
  description: string;
}

export interface Product {
  id: string;
  name: string;
  price: number;
  quantity: number;
  state: ProductState;
  category: Category;
}

export interface ProductDetails {
  id: string;
  name: string;
  price: number;
  quantity: number;
  state: ProductState;
  categoryId: string;
}

export interface CategoryRequest {
  name: string;
  description: string;
}

export interface ProductRequest {
  name: string;
  price: number;
  quantity: number;
  categoryId: string;
}
