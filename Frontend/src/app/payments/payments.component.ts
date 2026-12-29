import { CommonModule, CurrencyPipe, DatePipe } from '@angular/common';
import { Component, OnInit, inject } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { HttpClient, HttpErrorResponse, HttpParams } from '@angular/common/http';
import { AuthService } from '../auth/auth.service';
import { IconComponent } from '../shared/icon.component';
import { NoticeComponent } from '../shared/notice.component';
import { SelectComponent, toOptions } from '../shared/select.component';

type PaymentStatus = 'PENDING' | 'PAID' | 'OVERDUE' | 'FAILED' | 'CANCELLED';
type CompensationStatus = 'PENDING' | 'PROCESSING' | 'PAID' | 'FAILED';
interface Payment {
  id: number; paymentReference: string; policyId: number; customerId: number;
  amount: number; dueDate: string | null; paymentDate: string | null;
  paymentMethod: string; status: PaymentStatus;
}
interface Compensation {
  id: number; sourceEventId: string; claimId: number; policyId: number;
  customerId: number; approvedAmount: number; deductible: number;
  coverageAmount: number; amount: number; approvalDate: string | null;
  paymentDate: string | null; status: CompensationStatus;
}
interface PaymentForm {
  policyId: number | null; customerId: number | null; paymentMethod: string;
}

@Component({
  selector: 'app-payments',
  standalone: true,
  imports: [CommonModule, FormsModule, CurrencyPipe, DatePipe, SelectComponent, IconComponent, NoticeComponent],
  templateUrl: './payments.component.html'
})
export class PaymentsComponent implements OnInit {
  private http = inject(HttpClient);
  private auth = inject(AuthService);

  // Paiements : AGENT et ADMIN. Indemnisations : GESTIONNAIRE et ADMIN.
  readonly canPayments = this.auth.can('payments');
  readonly canCompensations = this.auth.can('compensations');
  activeTab: 'payments' | 'compensations' = this.canPayments ? 'payments' : 'compensations';
  payments: Payment[] = [];
  compensations: Compensation[] = [];
  loading = false;
  saving = false;
  error = '';
  success = '';
  search = '';
  customerFilter = '';
  selectedPayment: Payment | null = null;
  selectedCompensation: Compensation | null = null;
  showForm = false;
  form: PaymentForm = this.emptyForm();
  readonly methods = toOptions({
    CARD: 'Carte bancaire', BANK_TRANSFER: 'Virement', CHEQUE: 'Chèque', CASH: 'Espèces'
  });

  ngOnInit(): void { this.loadAll(); }

  emptyForm(): PaymentForm {
    return { policyId: null, customerId: null, paymentMethod: 'CARD' };
  }

  loadAll(): void {
    if (this.canPayments) { this.loadPayments(); }
    if (this.canCompensations) { this.loadCompensations(); }
  }

  loadPayments(): void {
    this.loading = true;
    this.http.get<Payment[]>('/api/payments').subscribe({
      next: data => { this.payments = data ?? []; this.loading = false; },
      error: err => { this.loading = false; this.showError(err, 'Impossible de charger les paiements.'); }
    });
  }

  loadCompensations(): void {
    this.http.get<Compensation[]>('/api/compensations').subscribe({
      next: data => this.compensations = data ?? [],
      error: err => this.showError(err, 'Impossible de charger les indemnisations.')
    });
  }

  get filteredPayments(): Payment[] {
    const q = this.search.trim().toLowerCase();
    return this.payments.filter(p =>
      (!this.customerFilter || String(p.customerId) === this.customerFilter) &&
      (!q || [p.paymentReference, p.id, p.customerId, p.policyId, p.status, p.paymentMethod]
        .some(v => String(v).toLowerCase().includes(q)))
    );
  }

  get filteredCompensations(): Compensation[] {
    const q = this.search.trim().toLowerCase();
    return this.compensations.filter(c =>
      !q || [c.id, c.claimId, c.customerId, c.policyId, c.status, c.sourceEventId]
        .some(v => String(v ?? '').toLowerCase().includes(q))
    );
  }

  get totalPayments(): number { return this.payments.reduce((s, p) => s + Number(p.amount || 0), 0); }
  get paidPayments(): number { return this.payments.filter(p => p.status === 'PAID').length; }
  get pendingPayments(): number { return this.payments.filter(p => p.status === 'PENDING').length; }
  get totalCompensations(): number { return this.compensations.reduce((s, c) => s + Number(c.amount || 0), 0); }

  openCreate(): void {
    this.form = this.emptyForm();
    this.error = ''; this.success = ''; this.showForm = true;
  }

  createPayment(): void {
    this.error = ''; this.success = '';
    if (!this.form.policyId || !this.form.customerId) {
      this.error = 'Renseignez un contrat et un client.';
      return;
    }
    this.saving = true;
    const body = {
      policyId: Number(this.form.policyId),
      customerId: Number(this.form.customerId),
      paymentMethod: this.form.paymentMethod
    };
    this.http.post<Payment>('/api/payments', body).subscribe({
      next: p => {
        this.saving = false; this.showForm = false;
        this.success = `Paiement ${p.paymentReference || '#' + p.id} créé.`;
        this.loadPayments();
      },
      error: err => { this.saving = false; this.showError(err, 'La création du paiement a échoué.'); }
    });
  }

  updatePaymentStatus(p: Payment, status: PaymentStatus): void {
    const params = new HttpParams().set('status', status);
    this.http.patch<Payment>(`/api/payments/${p.id}/status`, null, { params }).subscribe({
      next: updated => { this.success = `Statut du paiement #${p.id} mis à jour.`; this.replacePayment(updated); },
      error: err => this.showError(err, 'Transition de statut refusée.')
    });
  }

  updateCompensationStatus(c: Compensation, status: CompensationStatus): void {
    const params = new HttpParams().set('status', status);
    this.http.patch<Compensation>(`/api/compensations/${c.id}/status`, null, { params }).subscribe({
      next: updated => {
        this.success = `Statut de l'indemnisation #${c.id} mis à jour.`;
        this.compensations = this.compensations.map(x => x.id === updated.id ? updated : x);
        this.selectedCompensation = updated;
      },
      error: err => this.showError(err, 'Transition de statut refusée.')
    });
  }

  openPayment(p: Payment): void { this.selectedPayment = p; this.selectedCompensation = null; }
  openCompensation(c: Compensation): void { this.selectedCompensation = c; this.selectedPayment = null; }
  closeDetails(): void { this.selectedPayment = null; this.selectedCompensation = null; }

  private replacePayment(updated: Payment): void {
    this.payments = this.payments.map(p => p.id === updated.id ? updated : p);
    this.selectedPayment = updated;
  }

  private showError(err: unknown, fallback: string): void {
    const e = err as HttpErrorResponse;
    this.error = typeof e?.error === 'string' ? e.error : (e?.error?.message || fallback);
    this.success = '';
  }

  statusLabel(status: string): string {
    const labels: Record<string, string> = {
      PENDING: 'En attente', PAID: 'Payé', OVERDUE: 'En retard',
      FAILED: 'Échoué', CANCELLED: 'Annulé', PROCESSING: 'En traitement'
    };
    return labels[status] || status;
  }

  paymentCanBecomePaid(p: Payment): boolean { return p.status === 'PENDING' || p.status === 'OVERDUE'; }
  compensationNext(c: Compensation): CompensationStatus[] {
    if (c.status === 'PENDING') return ['PROCESSING'];
    if (c.status === 'PROCESSING') return ['PAID', 'FAILED'];
    if (c.status === 'FAILED') return ['PROCESSING'];
    return [];
  }
}
