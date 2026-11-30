export interface Customer {
  id: string;
  name: string;
  address: string;
  email: string;
  phone: string;
}

export interface CustomerRequest {
  name: string;
  address: string;
  email: string;
  phone: string;
}
