import { Routes } from '@angular/router';
import { requires } from './auth/permission.guard';
import { ClaimsComponent } from './claims/claims.component';
import { CustomersComponent } from './customers/customers.component';
import { MySpaceComponent } from './my-space/my-space.component';
import { NoAccessComponent } from './no-access/no-access.component';
import { PaymentsComponent } from './payments/payments.component';
import { PoliciesComponent } from './policies/policies.component';
import { RisksComponent } from './risks/risks.component';

export const routes: Routes = [
  { path: '', pathMatch: 'full', redirectTo: 'customers' },
  { path: 'customers', component: CustomersComponent, canActivate: [requires('customers.read')] },
  { path: 'policies', component: PoliciesComponent, canActivate: [requires('policies.read')] },
  { path: 'claims', component: ClaimsComponent, canActivate: [requires('claims.read')] },
  { path: 'risks', component: RisksComponent, canActivate: [requires('risks')] },
  { path: 'payments', component: PaymentsComponent, canActivate: [requires('payments', 'compensations')] },
  { path: 'my-space', component: MySpaceComponent, canActivate: [requires('my-space')] },
  { path: 'no-access', component: NoAccessComponent },
  { path: '**', redirectTo: 'customers' }
];
