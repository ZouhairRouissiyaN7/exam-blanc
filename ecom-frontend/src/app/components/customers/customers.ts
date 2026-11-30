import { Component, OnInit, inject, signal } from '@angular/core';
import { Router } from '@angular/router';
import { finalize } from 'rxjs';
import { Customer } from '../../models/customer.model';
import { AuthService } from '../../services/auth.service';
import { CustomerService } from '../../services/customer.service';

@Component({
  selector: 'app-customers',
  templateUrl: './customers.html',
})
export class Customers implements OnInit {
  private readonly customerService = inject(CustomerService);
  private readonly router = inject(Router);

  protected readonly isAdmin = inject(AuthService).isAdmin;
  protected readonly customers = signal<Customer[]>([]);
  protected readonly loading = signal(false);
  protected readonly errorMessage = signal('');

  ngOnInit() {
    this.loading.set(true);
    this.customerService
      .getCustomers()
      .pipe(finalize(() => this.loading.set(false)))
      .subscribe({
        next: (data) => this.customers.set(data),
        error: () => this.errorMessage.set('Impossible de charger les clients.'),
      });
  }

  protected newCustomer() {
    this.router.navigateByUrl('/customers/new');
  }

  protected editCustomer(customer: Customer) {
    this.router.navigateByUrl('/customers/edit/' + customer.id);
  }
}
