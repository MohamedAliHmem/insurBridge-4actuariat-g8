import { DatePipe } from '@angular/common';
import { HttpErrorResponse } from '@angular/common/http';
import { Component, OnInit, inject } from '@angular/core';
import { FormsModule, NgForm } from '@angular/forms';
import { Claim } from '../claims/claim.model';
import { ClaimService } from '../claims/claim.service';
import { Customer } from '../customers/customer.model';
import { CustomerService } from '../customers/customer.service';
import { FieldErrorComponent } from '../shared/field-error.component';
import { IconComponent } from '../shared/icon.component';
import { errorMessage } from '../shared/http-error';
import { NoticeComponent } from '../shared/notice.component';
import { SelectComponent, SelectOption } from '../shared/select.component';
import { Tab, TabsComponent, statusTabs } from '../shared/tabs.component';
import {
  FACTOR_LABELS, MISSING_FACTOR_LABELS, RISK_LEVEL_LABELS, RiskAssessment
} from './risk.model';
import { RiskService } from './risk.service';

@Component({
  selector: 'app-risks',
  standalone: true,
  imports: [
    FormsModule, DatePipe, SelectComponent, FieldErrorComponent,
    IconComponent, NoticeComponent, TabsComponent
  ],
  templateUrl: './risks.component.html'
})
export class RisksComponent implements OnInit {
  private readonly service = inject(RiskService);
  private readonly claimService = inject(ClaimService);
  private readonly customerService = inject(CustomerService);

  readonly levelLabels = RISK_LEVEL_LABELS;

  assessments: RiskAssessment[] = [];
  tabs: Tab[] = [];
  claims: Claim[] = [];
  customers: Customer[] = [];
  claimOptions: SelectOption[] = [];
  selected: RiskAssessment | null = null;
  loading = false;
  saving = false;
  error = '';
  success = '';

  search = '';
  level = ''; // onglet choisi

  showForm = false;
  claimToAnalyse: Claim | null = null;
  formError = '';

  ngOnInit(): void {
    this.load();
    this.customerService.search('', '', '').subscribe({
      next: data => { this.customers = data; this.buildClaimOptions(); },
      error: () => this.customers = []
    });
  }

  load(): void {
    this.loading = true;
    this.error = '';
    this.service.getAll().subscribe({
      next: data => {
        this.assessments = data;
        this.loading = false;
        this.tabs = statusTabs({ HIGH: 'Élevés', MEDIUM: 'Moyens', LOW: 'Faibles' }, data.map(a => a.riskLevel));
        this.buildClaimOptions();
      },
      error: err => { this.loading = false; this.error = this.messageOf(err); }
    });
    this.claimService.getAll().subscribe({
      next: data => { this.claims = data; this.buildClaimOptions(); },
      error: () => this.claims = []
    });
  }

  get filtered(): RiskAssessment[] {
    const q = this.search.trim().toLowerCase();
    return this.assessments.filter(a =>
      (!this.level || a.riskLevel === this.level) &&
      (!q || `${this.claimReference(a.claimId)} ${this.customerName(a.customerId)}`.toLowerCase().includes(q)));
  }

  customerName(id: number): string {
    const c = this.customers.find(x => x.id === id);
    return c ? `${c.firstName} ${c.lastName}` : `Client #${id}`;
  }

  claimReference(id: number): string {
    return this.claims.find(c => c.id === id)?.claimReference ?? `Sinistre #${id}`;
  }

  factorsOf(a: RiskAssessment): { text: string; points: number }[] {
    return a.factorsSummary.filter(f => f in FACTOR_LABELS).map(f => FACTOR_LABELS[f]);
  }

  missingOf(a: RiskAssessment): string {
    return a.factorsSummary.filter(f => f in MISSING_FACTOR_LABELS).map(f => MISSING_FACTOR_LABELS[f]).join(', ');
  }

  openForm(): void {
    this.claimToAnalyse = null;
    this.formError = ''; this.success = '';
    this.load();
    this.showForm = true;
  }

  analyse(f: NgForm): void {
    this.formError = '';
    const claim = this.claimToAnalyse;
    if (!claim?.incidentDate) { f.control.markAllAsTouched(); return; }
    this.saving = true;
    this.service.analyse({
      claimId: claim.id, customerId: claim.customerId, policyId: claim.policyId,
      declarationDate: claim.submissionDate, incidentDate: claim.incidentDate,
      description: claim.description, estimatedAmount: claim.claimedAmount
    }).subscribe({
      next: a => {
        this.saving = false;
        this.showForm = false;
        this.selected = a;
        this.success = `${claim.claimReference} : risque ${this.levelLabels[a.riskLevel].toLowerCase()} (${a.riskScore}/100).`;
        this.load();
      },
      error: (err: HttpErrorResponse) => { this.saving = false; this.formError = this.messageOf(err); }
    });
  }

  /** Un sinistre n'est analysé qu'une fois, et il faut sa date d'incident pour calculer le délai. */
  private buildClaimOptions(): void {
    const done = new Set(this.assessments.map(a => a.claimId));
    this.claimOptions = this.claims.filter(c => !done.has(c.id) && c.incidentDate).map(c => ({
      value: c, label: c.claimReference, hint: `${this.customerName(c.customerId)} · ${c.claimedAmount} TND`
    }));
  }

  private messageOf(err: HttpErrorResponse): string { return errorMessage(err, 'risk-analytics-python'); }
}
