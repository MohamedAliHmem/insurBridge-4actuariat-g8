import { Routes } from '@angular/router';
import { ClaimsComponent } from './claims/claims.component';
import { CustomersComponent } from './customers/customers.component';
import { PaymentsComponent } from './payments/payments.component';
import { PoliciesComponent } from './policies/policies.component';
import { RisksComponent } from './risks/risks.component';

export const routes: Routes = [
  { path: '', pathMatch: 'full', redirectTo: 'customers' },
  { path: 'customers', component: CustomersComponent },
  { path: 'policies', component: PoliciesComponent },
  { path: 'claims', component: ClaimsComponent },
  { path: 'risks', component: RisksComponent },
  { path: 'payments', component: PaymentsComponent },
  { path: '**', redirectTo: 'customers' }
];
