import { Component, OnInit, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { finalize } from 'rxjs';
import { Category } from '../../models/inventory.model';
import { AuthService } from '../../services/auth.service';
import { InventoryService } from '../../services/inventory.service';

@Component({
  selector: 'app-categories',
  imports: [ReactiveFormsModule],
  templateUrl: './categories.html',
})
export class Categories implements OnInit {
  private readonly formBuilder = inject(FormBuilder);
  private readonly inventoryService = inject(InventoryService);

  protected readonly isAdmin = inject(AuthService).isAdmin;
  protected readonly categories = signal<Category[]>([]);
  protected readonly loading = signal(false);
  protected readonly errorMessage = signal('');

  protected readonly form = this.formBuilder.nonNullable.group({
    name: ['', Validators.required],
    description: [''],
  });

  ngOnInit() {
    this.loadCategories();
  }

  protected onSubmit() {
    if (this.form.invalid || this.loading()) {
      return;
    }
    this.loading.set(true);
    this.errorMessage.set('');
    this.inventoryService
      .createCategory(this.form.getRawValue())
      .pipe(finalize(() => this.loading.set(false)))
      .subscribe({
        next: () => {
          this.form.reset();
          setTimeout(() => this.loadCategories(), 500);
        },
        error: (err) => this.errorMessage.set(err.error || 'Création impossible.'),
      });
  }

  private loadCategories() {
    this.inventoryService.getCategories().subscribe({
      next: (data) => this.categories.set(data),
      error: () => this.errorMessage.set('Impossible de charger les catégories.'),
    });
  }
}
