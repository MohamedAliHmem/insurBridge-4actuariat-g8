import { CurrencyPipe, DatePipe } from '@angular/common';
import { HttpErrorResponse } from '@angular/common/http';
import { Component, OnInit, inject } from '@angular/core';
import { FormsModule, NgForm } from '@angular/forms';
import { AuthService } from '../auth/auth.service';
import { Customer } from '../customers/customer.model';
import { CustomerService } from '../customers/customer.service';
import { Policy } from '../policies/policy.model';
import { PolicyService } from '../policies/policy.service';
import { RISK_LEVEL_LABELS } from '../risks/risk.model';
import { ConfirmService } from '../shared/confirm.service';
import { today } from '../shared/date';
import { DatePickerComponent } from '../shared/date-picker.component';
import { FieldErrorComponent } from '../shared/field-error.component';
import { IconComponent } from '../shared/icon.component';
import { errorMessage } from '../shared/http-error';
import { NoticeComponent } from '../shared/notice.component';
import { SelectComponent, SelectOption } from '../shared/select.component';
import { StepsComponent } from '../shared/steps.component';
import { Tab, TabsComponent, statusTabs } from '../shared/tabs.component';
import {
  CLAIM_STATUS_LABELS, CLAIM_TRANSITIONS, CLAIM_TYPE_LABELS, Claim, ClaimStatus, claimStepIndex, claimSteps
} from './claim.model';
import { ClaimService } from './claim.service';

interface ClaimForm {
  policy: Policy | null;
  description: string;
  claimedAmount: number | null;
  incidentDate: string;
  incidentCity: string;
}

@Component({
  selector: 'app-claims',
  standalone: true,
  imports: [
    FormsModule, DatePipe, CurrencyPipe, SelectComponent,
    FieldErrorComponent, IconComponent, NoticeComponent, TabsComponent,
    DatePickerComponent, StepsComponent
  ],
  templateUrl: './claims.component.html'
})
export class ClaimsComponent implements OnInit {
  private readonly service = inject(ClaimService);
  private readonly policyService = inject(PolicyService);
  private readonly customerService = inject(CustomerService);
  private readonly confirm = inject(ConfirmService);
  readonly auth = inject(AuthService);

  readonly statusLabels = CLAIM_STATUS_LABELS;
  readonly typeLabels = CLAIM_TYPE_LABELS;
  readonly riskLabels = RISK_LEVEL_LABELS;
  readonly transitions = CLAIM_TRANSITIONS;
  readonly stepIndex = claimStepIndex;
  readonly stepsOf = claimSteps;
  readonly maxIncidentDate = today();

  claims: Claim[] = [];
  tabs: Tab[] = [];
  policies: Policy[] = [];
  customers: Customer[] = [];
  policyOptions: SelectOption[] = [];
  selected: Claim | null = null;
  loading = false;
  saving = false;
  error = '';
  success = '';

  // MS3 n'a pas d'API de recherche : on filtre la liste déjà chargée
  search = '';
  status = ''; // onglet choisi

  // Formulaire : editing === null => déclaration, sinon modification
  showForm = false;
  editing: Claim | null = null;
  form: ClaimForm = this.emptyForm();
  formError = '';

  // Fenêtre d'approbation
  approving: Claim | null = null;
  approvedAmount: number | null = null;

  ngOnInit(): void {
    this.load();
    this.loadPolicies();
    this.customerService.search('', '', '').subscribe({
      next: data => { this.customers = data; this.buildPolicyOptions(); },
      error: () => this.customers = []
    });
  }

  load(): void {
    this.loading = true;
    this.error = '';
    this.service.getAll().subscribe({
      next: data => {
        this.claims = data;
        // La fiche ouverte suit la liste : « Actualiser » affiche aussi le nouveau risque
        this.selected = data.find(c => c.id === this.selected?.id) ?? null;
        this.loading = false;
        this.tabs = statusTabs(
          { SUBMITTED: 'Déclarés', UNDER_REVIEW: 'En examen', APPROVED: 'Approuvés', REJECTED: 'Rejetés', CLOSED: 'Clôturés' },
          data.map(c => c.status));
      },
      error: err => { this.loading = false; this.error = this.messageOf(err); }
    });
  }

  private loadPolicies(): void {
    this.policyService.getAll().subscribe({
      next: data => { this.policies = data; this.buildPolicyOptions(); },
      error: () => this.policies = []
    });
  }

  get filtered(): Claim[] {
    const q = this.search.trim().toLowerCase();
    return this.claims.filter(c =>
      (!this.status || c.status === this.status) &&
      (!q || `${c.claimReference} ${this.customerName(c.customerId)} ${this.policyNumber(c.policyId)}`
        .toLowerCase().includes(q)));
  }

  /** Seul un contrat actif peut faire l'objet d'un sinistre. */
  private buildPolicyOptions(): void {
    this.policyOptions = this.policies.filter(p => p.status === 'ACTIVE').map(p => ({
      value: p, label: p.policyNumber,
      hint: `${this.customerName(p.customerId)} · ${CLAIM_TYPE_LABELS[p.insuranceType]}`
    }));
  }

  customerName(id: number): string {
    const c = this.customers.find(x => x.id === id);
    return c ? `${c.firstName} ${c.lastName}` : `Client #${id}`;
  }

  policyNumber(id: number): string {
    return this.policies.find(p => p.id === id)?.policyNumber ?? `Contrat #${id}`;
  }

  openCreate(): void {
    this.editing = null;
    this.loadPolicies();
    this.form = this.emptyForm();
    this.formError = ''; this.success = '';
    this.showForm = true;
  }

  /** Même règle que MS3 : un dossier n'est modifiable que tant que l'examen n'a pas commencé. */
  canEdit(c: Claim): boolean { return c.status === 'SUBMITTED' && this.auth.can('claims.edit'); }

  openEdit(c: Claim): void {
    this.editing = c;
    this.form = {
      policy: this.policies.find(p => p.id === c.policyId) ?? null,
      description: c.description, claimedAmount: c.claimedAmount,
      incidentDate: c.incidentDate ?? '', incidentCity: c.incidentCity ?? ''
    };
    this.formError = ''; this.success = '';
    this.showForm = true;
  }

  async remove(c: Claim): Promise<void> {
    if (!await this.confirm.ask({
      title: 'Supprimer ce sinistre ?',
      message: `Le dossier ${c.claimReference} sera définitivement supprimé.`,
      action: 'Supprimer', danger: true
    })) { return; }
    this.error = ''; this.success = '';
    this.saving = true;
    this.service.delete(c.id).subscribe({
      next: () => {
        this.saving = false;
        this.selected = null;
        this.success = `Sinistre ${c.claimReference} supprimé.`;
        this.load();
      },
      error: err => { this.saving = false; this.error = this.messageOf(err); }
    });
  }

  get incidentDateError(): string {
    const { policy, incidentDate } = this.form;
    if (!incidentDate) { return ''; }
    if (incidentDate > today()) { return "La date de l'incident ne peut pas être dans le futur."; }
    if (policy && (incidentDate < policy.startDate || incidentDate > policy.endDate)) {
      return "Le contrat ne couvre pas la date de l'incident.";
    }
    return '';
  }

  save(f: NgForm): void {
    this.formError = '';
    const { policy, claimedAmount, incidentDate, incidentCity, description } = this.form;
    const editing = this.editing;
    if (f.invalid || this.incidentDateError || (!editing && !policy) || claimedAmount === null) {
      f.control.markAllAsTouched();
      this.formError = 'Corrigez les champs indiqués en rouge.';
      return;
    }
    this.saving = true;
    const details = {
      description: description.trim(), claimedAmount, incidentDate, incidentCity: incidentCity.trim() || null
    };
    // Le client et le type viennent du contrat : aucun risque d'incohérence de saisie.
    const request = editing
      ? this.service.update(editing.id, details)
      : this.service.create({
          policyId: policy!.id, customerId: policy!.customerId, claimType: policy!.insuranceType, ...details
        });
    request.subscribe({
      next: c => {
        this.saving = false;
        this.showForm = false;
        this.selected = c;
        this.success = `Sinistre ${c.claimReference} ${editing ? 'modifié' : 'déclaré'}.`;
        this.load();
      },
      error: (err: HttpErrorResponse) => { this.saving = false; this.formError = this.messageOf(err); }
    });
  }

  async changeStatus(c: Claim, status: ClaimStatus): Promise<void> {
    if (status === 'APPROVED') {
      this.approving = c;
      this.approvedAmount = c.claimedAmount;
      this.formError = '';
      return;
    }
    if (status === 'REJECTED' && !await this.confirm.ask({
      title: 'Rejeter ce sinistre ?',
      message: `Le dossier ${c.claimReference} ne donnera lieu à aucune indemnisation.`,
      action: 'Rejeter', danger: true
    })) { return; }
    this.error = '';
    this.sendStatus(c, status);
  }

  /** Le gestionnaire choisit le montant ; la franchise et le plafond sont appliqués ensuite par MS4. */
  approve(f: NgForm): void {
    this.formError = '';
    const c = this.approving;
    if (f.invalid || !c || this.approvedAmount === null) {
      f.control.markAllAsTouched();
      this.formError = 'Corrigez les champs indiqués en rouge.';
      return;
    }
    this.sendStatus(c, 'APPROVED', this.approvedAmount);
  }

  private sendStatus(c: Claim, status: ClaimStatus, approvedAmount?: number): void {
    this.success = '';
    this.saving = true;
    this.service.updateStatus(c.id, status, approvedAmount).subscribe({
      next: updated => {
        this.saving = false;
        this.approving = null;
        this.selected = updated;
        this.success = `Sinistre ${updated.claimReference} : statut « ${this.statusLabels[updated.status]} ».`;
        this.load();
      },
      error: err => {
        this.saving = false;
        if (this.approving) { this.formError = this.messageOf(err); } else { this.error = this.messageOf(err); }
      }
    });
  }

  private emptyForm(): ClaimForm {
    return { policy: null, description: '', claimedAmount: null, incidentDate: '', incidentCity: '' };
  }

  private messageOf(err: HttpErrorResponse): string { return errorMessage(err, 'claims-center'); }
}
