import { Component, OnInit, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { ActivatedRoute, Router } from '@angular/router';
import { finalize } from 'rxjs';
import { CustomerService } from '../../services/customer.service';

@Component({
  selector: 'app-customer-form',
  imports: [ReactiveFormsModule],
  templateUrl: './customer-form.html',
})
export class CustomerForm implements OnInit {
  private readonly formBuilder = inject(FormBuilder);
  private readonly customerService = inject(CustomerService);
  private readonly route = inject(ActivatedRoute);
  private readonly router = inject(Router);

  protected readonly customerId = this.route.snapshot.paramMap.get('id');
  protected readonly loading = signal(false);
  protected readonly errorMessage = signal('');

  protected readonly form = this.formBuilder.nonNullable.group({
    name: ['', Validators.required],
    address: [''],
    email: ['', [Validators.required, Validators.email]],
    phone: [''],
  });

  ngOnInit() {
    if (this.customerId) {
      this.customerService.getCustomer(this.customerId).subscribe({
        next: (customer) => this.form.patchValue(customer),
        error: () => this.errorMessage.set('Client introuvable.'),
      });
    }
  }

  protected isInvalid(field: 'name' | 'email') {
    const control = this.form.controls[field];
    return control.invalid && control.touched;
  }

  protected onSubmit() {
    if (this.form.invalid || this.loading()) {
      return;
    }
    this.loading.set(true);
    this.errorMessage.set('');
    const request = this.form.getRawValue();
    const action = this.customerId
      ? this.customerService.updateCustomer(this.customerId, request)
      : this.customerService.createCustomer(request);
    action.pipe(finalize(() => this.loading.set(false))).subscribe({
      next: () => this.router.navigateByUrl('/customers'),
      error: (err) => this.errorMessage.set(err.error || 'Enregistrement impossible.'),
    });
  }

  protected cancel() {
    this.router.navigateByUrl('/customers');
  }
}
