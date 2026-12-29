import { CurrencyPipe, DatePipe } from '@angular/common';
import { HttpErrorResponse } from '@angular/common/http';
import { Component, OnInit, inject } from '@angular/core';
import { FormsModule, NgForm } from '@angular/forms';
import { AuthService } from '../auth/auth.service';
import { CLAIM_STATUS_LABELS, claimStepIndex, claimSteps } from '../claims/claim.model';
import { FREQUENCY_LABELS, INSURANCE_TYPE_LABELS, InsuranceType, POLICY_STATUS_LABELS } from '../policies/policy.model';
import { today } from '../shared/date';
import { DatePickerComponent } from '../shared/date-picker.component';
import { FieldErrorComponent } from '../shared/field-error.component';
import { errorMessage } from '../shared/http-error';
import { IconComponent, IconName } from '../shared/icon.component';
import { NoticeComponent } from '../shared/notice.component';
import { SelectComponent, SelectOption } from '../shared/select.component';
import { StepsComponent } from '../shared/steps.component';
import { MyClaim, MyPayment, MyPolicy, PAYMENT_STATUS_LABELS } from './my-space.model';
import { MySpaceService } from './my-space.service';

@Component({
  selector: 'app-my-space',
  standalone: true,
  imports: [
    FormsModule, CurrencyPipe, DatePipe, DatePickerComponent, FieldErrorComponent,
    IconComponent, NoticeComponent, SelectComponent, StepsComponent
  ],
  templateUrl: './my-space.component.html'
})
export class MySpaceComponent implements OnInit {
  private readonly service = inject(MySpaceService);
  readonly auth = inject(AuthService);

  readonly typeLabels = INSURANCE_TYPE_LABELS;
  readonly typeIcons: Record<InsuranceType, IconName> = { AUTO: 'auto', HOME: 'home', HEALTH: 'health', TRAVEL: 'travel' };
  readonly policyLabels = POLICY_STATUS_LABELS;
  readonly frequencyLabels = FREQUENCY_LABELS;
  readonly claimLabels = CLAIM_STATUS_LABELS;
  readonly paymentLabels = PAYMENT_STATUS_LABELS;
  readonly stepsOf = claimSteps;
  readonly stepIndex = claimStepIndex;
  readonly maxIncidentDate = today();

  policies: MyPolicy[] = [];
  claims: MyClaim[] = [];
  payments: MyPayment[] = [];
  policyOptions: SelectOption[] = [];
  loading = true;
  error = '';
  success = '';

  showForm = false;
  saving = false;
  formError = '';
  form = this.emptyForm();

  ngOnInit(): void { this.load(); }

  /** Trois appels séparés : si un service est en panne, les autres rubriques s'affichent quand même. */
  load(): void {
    this.error = '';
    this.service.policies().subscribe({
      next: data => {
        this.policies = data;
        this.policyOptions = data.filter(p => p.status === 'ACTIVE')
          .map(p => ({ value: p, label: p.policyNumber, hint: this.typeLabels[p.insuranceType] }));
        this.loading = false;
      },
      error: err => { this.loading = false; this.error = this.messageOf(err); }
    });
    this.service.claims().subscribe({ next: data => this.claims = [...data].reverse(), error: err => this.error = this.messageOf(err) });
    this.service.payments().subscribe({ next: data => this.payments = [...data].reverse(), error: err => this.error = this.messageOf(err) });
  }

  policyNumber(id: number): string { return this.policies.find(p => p.id === id)?.policyNumber ?? `Contrat #${id}`; }

  openForm(policy: MyPolicy | null = null): void {
    this.form = { ...this.emptyForm(), policy };
    this.formError = ''; this.success = '';
    this.showForm = true;
  }

  get incidentDateError(): string {
    const { policy, incidentDate } = this.form;
    if (!incidentDate) { return ''; }
    if (incidentDate > today()) { return "La date de l'incident ne peut pas être dans le futur."; }
    return policy && (incidentDate < policy.startDate || incidentDate > policy.endDate)
      ? "Votre contrat ne couvre pas la date de l'incident." : '';
  }

  declare(f: NgForm): void {
    this.formError = '';
    const { policy, incidentDate, claimedAmount, description } = this.form;
    if (f.invalid || this.incidentDateError || !policy || claimedAmount === null) {
      f.control.markAllAsTouched();
      this.formError = 'Corrigez les champs indiqués en rouge.';
      return;
    }
    this.saving = true;
    this.service.declareClaim({ policyId: policy.id, incidentDate, claimedAmount, description }).subscribe({
      next: c => {
        this.saving = false;
        this.showForm = false;
        this.success = `Votre sinistre ${c.claimReference} est déclaré. Un gestionnaire va l'examiner.`;
        this.load();
      },
      error: (err: HttpErrorResponse) => {
        this.saving = false;
        const details = Object.values(err.error?.errors ?? {});
        this.formError = details.length ? details.join('. ') : this.messageOf(err);
      }
    });
  }

  private emptyForm(): { policy: MyPolicy | null; incidentDate: string; claimedAmount: number | null; description: string } {
    return { policy: null, incidentDate: '', claimedAmount: null, description: '' };
  }

  private messageOf(err: HttpErrorResponse): string { return errorMessage(err, 'customer-center'); }
}
