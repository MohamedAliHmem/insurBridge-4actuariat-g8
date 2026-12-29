import { DatePipe } from '@angular/common';
import { HttpErrorResponse } from '@angular/common/http';
import { Component, OnInit, inject } from '@angular/core';
import { FormsModule, NgForm } from '@angular/forms';
import { Subscription } from 'rxjs';
import { AuthService } from '../auth/auth.service';
import { ConfirmService } from '../shared/confirm.service';
import { yearsAgo } from '../shared/date';
import { DatePickerComponent } from '../shared/date-picker.component';
import { FieldErrorComponent } from '../shared/field-error.component';
import { IconComponent } from '../shared/icon.component';
import { errorMessage } from '../shared/http-error';
import { NoticeComponent } from '../shared/notice.component';
import { SelectComponent, toOptions } from '../shared/select.component';
import { Tab, TabsComponent, statusTabs } from '../shared/tabs.component';
import {
  Customer, CustomerRequest, CustomerStatus, PROFESSION_LABELS
} from './customer.model';
import { CustomerService } from './customer.service';

@Component({
  selector: 'app-customers',
  standalone: true,
  imports: [
    FormsModule, DatePipe, SelectComponent, FieldErrorComponent,
    IconComponent, NoticeComponent, TabsComponent, DatePickerComponent
  ],
  templateUrl: './customers.component.html'
})
export class CustomersComponent implements OnInit {
  private readonly service = inject(CustomerService);
  private readonly confirm = inject(ConfirmService);
  readonly auth = inject(AuthService);

  readonly professionLabels = PROFESSION_LABELS;
  readonly professionOptions = toOptions(PROFESSION_LABELS);

  // Mêmes formats que dans CustomerRequest.java et Address.java
  readonly namePattern = /^\p{L}[\p{L} '’-]{1,49}$/u; // \p{L} : une lettre, dans tout alphabet
  readonly nationalIdPattern = '\\d{8}|[A-Za-z][A-Za-z0-9]{5,8}';
  readonly emailPattern = '[^@\\s]+@[^@\\s]+\\.[^@\\s]{2,}';
  readonly phonePattern = '\\d{8}|\\+\\d{8,15}';
  readonly postalCodePattern = '\\d{4}';
  readonly maxBirthDate = yearsAgo(18);
  readonly minBirthDate = yearsAgo(120);

  customers: Customer[] = [];
  tabs: Tab[] = [];
  private request?: Subscription;
  private searchTimer?: ReturnType<typeof setTimeout>;
  selected: Customer | null = null;
  loading = false;
  saving = false;
  error = '';
  success = '';

  // Critères de recherche, envoyés au backend
  keyword = '';
  status = ''; // onglet choisi
  city = '';

  // Formulaire : editingId === null => création, sinon modification
  showForm = false;
  editingId: number | null = null;
  form: CustomerRequest = this.emptyForm();
  formError = '';
  fieldErrors: Record<string, string> = {};

  ngOnInit(): void { this.load(); }

  get filtered(): Customer[] { return this.customers.filter(c => !this.status || c.status === this.status); }

  /** Relance la recherche quand l'utilisateur a fini de taper, pas à chaque lettre. */
  searchSoon(): void {
    clearTimeout(this.searchTimer);
    this.searchTimer = setTimeout(() => this.load(), 300);
  }

  load(): void {
    this.loading = true;
    this.error = '';
    this.request?.unsubscribe(); // une réponse plus ancienne ne doit pas écraser la nouvelle
    this.request = this.service.search(this.keyword, '', this.city).subscribe({
      next: data => {
        this.customers = data;
        this.loading = false;
        this.tabs = statusTabs({ ACTIVE: 'Actifs', INACTIVE: 'Inactifs' }, data.map(c => c.status));
      },
      error: err => { this.loading = false; this.error = this.messageOf(err); }
    });
  }

  openCreate(): void {
    this.editingId = null;
    this.openForm(this.emptyForm());
  }

  openEdit(c: Customer): void {
    this.editingId = c.id;
    // On copie les champs un par un : modifier le formulaire ne doit pas modifier la liste.
    this.openForm({
      nationalId: c.nationalId, firstName: c.firstName, lastName: c.lastName,
      email: c.email, phone: c.phone, birthDate: c.birthDate, profession: c.profession,
      address: { street: c.address.street, city: c.address.city, postalCode: c.address.postalCode }
    });
  }

  get birthDateError(): string {
    const date = this.form.birthDate;
    if (!date) { return ''; }
    if (date > this.maxBirthDate) { return 'Le client doit avoir au moins 18 ans.'; }
    return date < this.minBirthDate ? 'La date de naissance est trop ancienne.' : '';
  }

  /** Accepte « 20 123 456 » : on retire les espaces avant de contrôler le format. */
  setPhone(value: string): void { this.form.phone = value.replace(/[\s.-]/g, ''); }

  save(f: NgForm): void {
    this.formError = '';
    this.fieldErrors = {};
    if (f.invalid || this.birthDateError) {
      f.control.markAllAsTouched();
      this.formError = 'Corrigez les champs indiqués en rouge.';
      return;
    }
    this.saving = true;
    const editing = this.editingId !== null;
    const request = this.editingId !== null
      ? this.service.update(this.editingId, this.form)
      : this.service.create(this.form);

    request.subscribe({
      next: c => {
        this.saving = false;
        this.showForm = false;
        this.selected = c;
        this.success = `Client ${c.firstName} ${c.lastName} ${editing ? 'modifié' : 'créé'}.`;
        this.load();
      },
      error: (err: HttpErrorResponse) => {
        this.saving = false;
        this.formError = this.messageOf(err);
        // 400 : le GlobalExceptionHandler renvoie { errors: { champ: message } }
        this.fieldErrors = err.error?.errors ?? {};
      }
    });
  }

  async toggleStatus(c: Customer): Promise<void> {
    const next: CustomerStatus = c.status === 'ACTIVE' ? 'INACTIVE' : 'ACTIVE';
    if (next === 'INACTIVE' && !await this.confirm.ask({
      title: `Désactiver ${c.firstName} ${c.lastName} ?`,
      message: 'Aucun nouveau contrat ne pourra être créé pour ce client. Vous pourrez le réactiver plus tard.',
      action: 'Désactiver', danger: true
    })) { return; }
    this.error = ''; this.success = '';
    this.service.updateStatus(c.id, next).subscribe({
      next: updated => {
        this.selected = updated;
        this.success = `Client ${updated.firstName} ${updated.lastName} ${next === 'ACTIVE' ? 'réactivé' : 'désactivé'}.`;
        this.load();
      },
      error: err => this.error = this.messageOf(err)
    });
  }

  initials(c: Customer): string { return (c.firstName.charAt(0) + c.lastName.charAt(0)).toUpperCase(); }

  statusLabel(status: CustomerStatus): string { return status === 'ACTIVE' ? 'Actif' : 'Inactif'; }

  private openForm(form: CustomerRequest): void {
    this.form = form;
    this.formError = ''; this.fieldErrors = {}; this.success = '';
    this.showForm = true;
  }

  private emptyForm(): CustomerRequest {
    return {
      nationalId: '', firstName: '', lastName: '', email: '', phone: '',
      birthDate: '', profession: 'EMPLOYEE',
      address: { street: '', city: '', postalCode: '' }
    };
  }

  private messageOf(err: HttpErrorResponse): string { return errorMessage(err, 'customer-center'); }
}
