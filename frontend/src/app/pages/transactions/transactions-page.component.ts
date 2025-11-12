import { Component, OnInit, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormArray, FormBuilder, NonNullableFormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { AccountsService } from '../../services/accounts.service';
import { TransactionsService } from '../../services/transactions.service';
import { Account } from '../../models/account.model';
import { FinancialTransaction, FinancialTransactionRequest } from '../../models/transaction.model';

@Component({
  selector: 'app-transactions-page',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule],
  templateUrl: './transactions-page.component.html',
  styleUrls: ['./transactions-page.component.css']
})
export class TransactionsPageComponent implements OnInit {
  private fb = inject(NonNullableFormBuilder);
  private accountsService = inject(AccountsService);
  private transactionsService = inject(TransactionsService);

  accounts: Account[] = [];
  transactions: FinancialTransaction[] = [];
  loading = false;
  error?: string;

  form = this.fb.group({
    transactionDate: ['', Validators.required],
    description: ['', [Validators.required, Validators.maxLength(160)]],
    reference: [''],
    entries: this.fb.array([])
  });

  get entries(): FormArray {
    return this.form.get('entries') as FormArray;
  }

  ngOnInit(): void {
    this.addEntry();
    this.addEntry();
    this.loadAccounts();
    this.loadTransactions();
  }

  addEntry(): void {
    this.entries.push(this.fb.group({
      accountId: ['', Validators.required],
      debit: [0, [Validators.required, Validators.min(0)]],
      credit: [0, [Validators.required, Validators.min(0)]]
    }));
  }

  removeEntry(index: number): void {
    if (this.entries.length > 2) {
      this.entries.removeAt(index);
    }
  }

  loadAccounts(): void {
    this.accountsService.list('', 0, 200).subscribe({
      next: (response) => (this.accounts = response.content),
      error: () => (this.error = 'Falha ao carregar contas.')
    });
  }

  loadTransactions(): void {
    this.loading = true;
    this.transactionsService.list(0, 50).subscribe({
      next: (response) => {
        this.transactions = response.content;
        this.loading = false;
      },
      error: () => {
        this.error = 'Falha ao carregar lançamentos.';
        this.loading = false;
      }
    });
  }

  total(field: 'debit' | 'credit'): number {
    return this.entries.controls
      .map((control) => Number(control.get(field)?.value || 0))
      .reduce((acc, value) => acc + value, 0);
  }

  submit(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }

    const debit = this.total('debit');
    const credit = this.total('credit');
    if (debit !== credit) {
      this.error = 'Débitos e créditos devem ser iguais.';
      return;
    }

    const raw = this.form.getRawValue() as {
      transactionDate: string;
      description: string;
      reference: string;
      entries: { accountId: string; debit: number; credit: number }[];
    };
    const payload: FinancialTransactionRequest = {
      transactionDate: raw.transactionDate,
      description: raw.description,
      reference: raw.reference,
      entries: raw.entries.map((entry: any) => ({
        accountId: entry.accountId,
        debit: Number(entry.debit),
        credit: Number(entry.credit)
      }))
    };

    this.transactionsService.create(payload).subscribe({
      next: (created) => {
        this.transactions = [created, ...this.transactions];
        this.form.reset();
        this.entries.clear();
        this.addEntry();
        this.addEntry();
        this.error = undefined;
      },
      error: (err) => {
        this.error = err?.error?.message ?? 'Falha ao salvar lançamento.';
      }
    });
  }
}
