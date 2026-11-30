export type OrderStatus =
  | 'CREATED'
  | 'ACTIVATED'
  | 'CANCELED'
  | 'IN_PREPARATION'
  | 'SHIPPED'
  | 'DELIVERED';

export const NEXT_STATUSES: Record<OrderStatus, OrderStatus[]> = {
  CREATED: ['ACTIVATED', 'CANCELED'],
  ACTIVATED: ['IN_PREPARATION', 'CANCELED'],
  IN_PREPARATION: ['SHIPPED', 'CANCELED'],
  SHIPPED: ['DELIVERED'],
  DELIVERED: [],
  CANCELED: [],
};

export interface OrderLine {
  id: string;
  productId: string;
  quantity: number;
  unitPrice: number;
  discount: number;
  total: number;
}

export interface Order {
  id: string;
  customerId: string;
  orderDate: string;
  deliveryDate: string;
  deliveryAddress: string;
  status: OrderStatus;
  lines: OrderLine[];
  total: number;
}

export interface OrderLineRequest {
  productId: string;
  quantity: number;
  discount: number;
}

export interface OrderRequest {
  customerId: string;
  deliveryDate: string;
  deliveryAddress: string;
  lines: OrderLineRequest[];
}

export interface DomainEvent {
  sequenceNumber: number;
  timestamp: string;
  payloadType: string;
  payload: unknown;
}
