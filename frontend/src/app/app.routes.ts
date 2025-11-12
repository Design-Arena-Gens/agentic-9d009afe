import { Routes } from '@angular/router';
import { DashboardPageComponent } from './pages/dashboard/dashboard-page.component';
import { AccountsPageComponent } from './pages/accounts/accounts-page.component';
import { TransactionsPageComponent } from './pages/transactions/transactions-page.component';
import { InvoicesPageComponent } from './pages/invoices/invoices-page.component';
import { PaymentsPageComponent } from './pages/payments/payments-page.component';

export const appRoutes: Routes = [
  { path: '', component: DashboardPageComponent },
  { path: 'accounts', component: AccountsPageComponent },
  { path: 'transactions', component: TransactionsPageComponent },
  { path: 'invoices', component: InvoicesPageComponent },
  { path: 'payments', component: PaymentsPageComponent },
  { path: '**', redirectTo: '' }
];
