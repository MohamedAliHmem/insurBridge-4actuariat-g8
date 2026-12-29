import { CurrencyPipe, DatePipe } from '@angular/common';
import { HttpErrorResponse } from '@angular/common/http';
import { Component, OnInit, inject } from '@angular/core';
import { FormsModule, NgForm } from '@angular/forms';
import { AuthService } from '../auth/auth.service';
import { Customer } from '../customers/customer.model';
import { CustomerService } from '../customers/customer.service';
import { ConfirmService } from '../shared/confirm.service';
import { toIsoDate, today } from '../shared/date';
import { DatePickerComponent } from '../shared/date-picker.component';
import { FieldErrorComponent } from '../shared/field-error.component';
import { IconComponent } from '../shared/icon.component';
import { errorMessage } from '../shared/http-error';
import { NoticeComponent } from '../shared/notice.component';
import { SelectComponent, SelectOption, toOptions } from '../shared/select.component';
import { Step, StepsComponent } from '../shared/steps.component';
import { Tab, TabsComponent, statusTabs } from '../shared/tabs.component';
import {
  FREQUENCY_LABELS, INSURANCE_TYPE_LABELS, InsuranceType, POLICY_STATUS_LABELS, POLICY_TRANSITIONS,
  Policy, PolicyRequest, PolicyStatus
} from './policy.model';
import { PolicyService } from './policy.service';

@Component({
  selector: 'app-policies',
  standalone: true,
  imports: [
    FormsModule, DatePipe, CurrencyPipe, SelectComponent,
    FieldErrorComponent, IconComponent, NoticeComponent, TabsComponent,
    DatePickerComponent, StepsComponent
  ],
  templateUrl: './policies.component.html'
})
export class PoliciesComponent implements OnInit {
  private readonly service = inject(PolicyService);
  private readonly customerService = inject(CustomerService);
  private readonly confirm = inject(ConfirmService);
  readonly auth = inject(AuthService);

  readonly statusLabels = POLICY_STATUS_LABELS;
  readonly typeLabels = INSURANCE_TYPE_LABELS;
  readonly frequencyLabels = FREQUENCY_LABELS;
  readonly transitions = POLICY_TRANSITIONS;
  readonly typeOptions = toOptions(INSURANCE_TYPE_LABELS);
  readonly frequencyOptions = toOptions(FREQUENCY_LABELS);
  readonly typeFilterOptions: SelectOption[] = [{ value: '', label: 'Tous les types' }, ...this.typeOptions];

  /** Aide à la saisie de l'objet assuré, selon le type d'assurance. */
  readonly itemHints: Record<InsuranceType, { description: string; reference: string; referenceExample: string }> = {
    AUTO: { description: 'Peugeot 208, 2022', reference: 'Immatriculation', referenceExample: '123 TU 4567' },
    HOME: { description: 'Appartement S+2', reference: 'Adresse ou titre foncier', referenceExample: '12 rue de la Liberté, Tunis' },
    HEALTH: { description: 'Assuré et ses deux enfants', reference: 'Référence', referenceExample: '' },
    TRAVEL: { description: 'Séjour en France', reference: 'Référence du voyage', referenceExample: 'Numéro de vol ou de dossier' }
  };

  policies: Policy[] = [];
  tabs: Tab[] = [];
  customers: Customer[] = [];
  customerOptions: SelectOption[] = [];
  selected: Policy | null = null;
  loading = false;
  saving = false;
  error = '';
  success = '';

  // MS2 n'a pas d'API de recherche : on filtre la liste déjà chargée
  search = '';
  status = ''; // onglet choisi
  type: InsuranceType | '' = '';

  showForm = false;
  editingId: number | null = null;
  policyNumber = '';
  form: PolicyRequest = this.emptyForm();
  formError = '';

  ngOnInit(): void {
    this.load();
    this.loadCustomers();
  }

  load(): void {
    this.loading = true;
    this.error = '';
    this.service.getAll().subscribe({
      next: data => {
        this.policies = data;
        this.loading = false;
        this.tabs = statusTabs(
          { DRAFT: 'Brouillons', ACTIVE: 'Actifs', SUSPENDED: 'Suspendus', EXPIRED: 'Expirés', CANCELLED: 'Annulés' },
          data.map(p => p.status));
      },
      error: err => { this.loading = false; this.error = this.messageOf(err); }
    });
  }

  /** Les noms viennent de MS1. Si MS1 est arrêté, la liste des contrats s'affiche quand même. */
  private loadCustomers(): void {
    this.customerService.search('', '', '').subscribe({
      next: data => {
        this.customers = data;
        // MS2 refuse un client inactif : on ne le propose pas.
        this.customerOptions = data.filter(c => c.status === 'ACTIVE')
          .map(c => ({ value: c.id, label: `${c.firstName} ${c.lastName}`, hint: `#${c.id} · ${c.email}` }));
      },
      error: () => this.customers = []
    });
  }

  get filtered(): Policy[] {
    const q = this.search.trim().toLowerCase();
    return this.policies.filter(p =>
      (!this.status || p.status === this.status) &&
      (!this.type || p.insuranceType === this.type) &&
      (!q || `${p.policyNumber} ${this.customerName(p.customerId)}`.toLowerCase().includes(q)));
  }

  customerName(id: number | null): string {
    const c = this.customers.find(x => x.id === id);
    return c ? `${c.firstName} ${c.lastName}` : `Client #${id}`;
  }

  /** Étapes affichées en haut de la fiche. */
  stepsOf(p: Policy): Step[] {
    const ended = p.status === 'EXPIRED' || p.status === 'CANCELLED';
    return [
      { label: 'Brouillon', tone: 'draft' },
      p.status === 'SUSPENDED' ? { label: 'Suspendu', tone: 'suspended' } : { label: 'Actif', tone: 'active' },
      ended ? { label: this.statusLabels[p.status], tone: p.status.toLowerCase() } : { label: 'Terminé', tone: 'expired' }
    ];
  }

  canEdit(p: Policy): boolean { return p.status !== 'EXPIRED' && p.status !== 'CANCELLED'; }

  openCreate(): void {
    this.editingId = null;
    this.loadCustomers();
    this.openForm(this.emptyForm());
    this.loadNextNumber();
  }

  /** Demande à MS2 le numéro que recevra le contrat. MS2 le recalcule à l'enregistrement. */
  loadNextNumber(): void {
    if (this.editingId !== null) { return; }
    const type = this.form.insuranceType;
    this.policyNumber = '';
    this.service.nextNumber(type).subscribe({
      next: r => { if (this.editingId === null && this.form.insuranceType === type) { this.policyNumber = r.policyNumber; } },
      error: () => this.policyNumber = ''
    });
  }

  openEdit(p: Policy): void {
    this.editingId = p.id;
    this.policyNumber = p.policyNumber;
    this.openForm({
      customerId: p.customerId, insuranceType: p.insuranceType,
      insuredItem: {
        description: p.insuredItem?.description ?? '', reference: p.insuredItem?.reference ?? '',
        estimatedValue: p.insuredItem?.estimatedValue ?? null
      },
      startDate: p.startDate, endDate: p.endDate, premiumAmount: p.premiumAmount,
      paymentFrequency: p.paymentFrequency, coverageAmount: p.coverageAmount, deductible: p.deductible
    });
  }

  // --- Contrôles qui comparent plusieurs champs. MS2 refait les mêmes : voir validateRequest(). ---

  get valueRequired(): boolean { return this.form.insuranceType === 'AUTO' || this.form.insuranceType === 'HOME'; }

  get endDateError(): string {
    const { startDate, endDate } = this.form;
    if (!startDate || !endDate) { return ''; }
    if (endDate <= startDate) { return 'La date de fin doit être postérieure à la date de début.'; }
    return this.editingId === null && endDate < today() ? 'Ce contrat serait déjà terminé.' : '';
  }

  get deductibleError(): string {
    const { deductible, coverageAmount } = this.form;
    return deductible !== null && coverageAmount !== null && deductible >= coverageAmount
      ? 'La franchise doit être inférieure au plafond.' : '';
  }

  get premiumError(): string {
    const { premiumAmount, coverageAmount } = this.form;
    return premiumAmount !== null && coverageAmount !== null && premiumAmount >= coverageAmount
      ? 'La prime doit être inférieure au plafond.' : '';
  }

  /** Propose une durée d'un an quand la date de fin est encore vide. */
  onStartDateChange(date: string): void {
    this.form.startDate = date;
    if (date && !this.form.endDate) {
      const [y, m, d] = date.split('-').map(Number);
      this.form.endDate = toIsoDate(new Date(y + 1, m - 1, d - 1));
    }
  }

  save(f: NgForm): void {
    this.formError = '';
    if (f.invalid || this.endDateError || this.deductibleError || this.premiumError) {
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
      next: p => {
        this.saving = false;
        this.showForm = false;
        this.selected = p;
        this.success = editing
          ? `Contrat ${p.policyNumber} modifié.`
          : `Contrat ${p.policyNumber} créé en brouillon. Activez-le pour qu'il soit valide.`;
        this.load();
      },
      error: (err: HttpErrorResponse) => {
        this.saving = false;
        // 400 : { errors: { champ: message } } si un champ est refusé par MS2
        const details = Object.values(err.error?.errors ?? {});
        if (err.status === 409) { this.loadNextNumber(); }
        this.formError = details.length ? details.join('. ') : this.messageOf(err);
      }
    });
  }

  async changeStatus(p: Policy, status: PolicyStatus): Promise<void> {
    if ((status === 'CANCELLED' || status === 'EXPIRED') && !await this.confirm.ask({
      title: status === 'CANCELLED' ? 'Annuler ce contrat ?' : 'Marquer ce contrat comme expiré ?',
      message: `Le contrat ${p.policyNumber} ne pourra plus être modifié ni réactivé.`,
      action: status === 'CANCELLED' ? 'Annuler le contrat' : 'Marquer expiré', danger: true
    })) { return; }
    this.error = ''; this.success = '';
    this.service.updateStatus(p.id, status).subscribe({
      next: updated => {
        this.selected = updated;
        this.success = `Contrat ${updated.policyNumber} : statut « ${this.statusLabels[updated.status]} ».`;
        this.load();
      },
      error: err => this.error = this.messageOf(err)
    });
  }

  private openForm(form: PolicyRequest): void {
    this.form = form;
    this.formError = ''; this.success = '';
    this.showForm = true;
  }

  private emptyForm(): PolicyRequest {
    return {
      customerId: null, insuranceType: 'AUTO',
      insuredItem: { description: '', reference: '', estimatedValue: null },
      startDate: '', endDate: '', premiumAmount: null, paymentFrequency: 'MONTHLY',
      coverageAmount: null, deductible: 0
    };
  }

  private messageOf(err: HttpErrorResponse): string { return errorMessage(err, 'ms2-policy'); }
}
