import { Component } from '@angular/core';
import { RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';
import { NgFor } from '@angular/common';

@Component({
  selector: 'app-root',
  standalone: true,
  imports: [RouterOutlet, RouterLink, RouterLinkActive, NgFor],
  templateUrl: './app.component.html',
  styleUrls: ['./app.component.css']
})
export class AppComponent {
  navItems = [
    { label: 'Dashboard', path: '' },
    { label: 'Contas Contábeis', path: 'accounts' },
    { label: 'Lançamentos', path: 'transactions' },
    { label: 'Faturas', path: 'invoices' },
    { label: 'Pagamentos', path: 'payments' }
  ];
}
