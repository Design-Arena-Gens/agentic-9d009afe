import { Component, OnInit, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { AccountsService } from '../../services/accounts.service';
import { Account, AccountRequest } from '../../models/account.model';
import { NonNullableFormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';

@Component({
  selector: 'app-accounts-page',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule],
  templateUrl: './accounts-page.component.html',
  styleUrls: ['./accounts-page.component.css']
})
export class AccountsPageComponent implements OnInit {
  private accountsService = inject(AccountsService);
  private fb = inject(NonNullableFormBuilder);

  accounts: Account[] = [];
  loading = false;
  editingId?: string;
  error?: string;

  accountForm = this.fb.group({
    code: ['', [Validators.required, Validators.maxLength(50)]],
    name: ['', [Validators.required, Validators.maxLength(120)]],
    type: ['ASSET', Validators.required],
    description: [''],
    parentId: ['']
  });

  ngOnInit(): void {
    this.fetchAccounts();
  }

  fetchAccounts(): void {
    this.loading = true;
    this.accountsService.list('', 0, 100).subscribe({
      next: (response) => {
        this.accounts = response.content;
        this.loading = false;
      },
      error: (err) => {
        this.error = err?.error?.message ?? 'Erro ao carregar contas.';
        this.loading = false;
      }
    });
  }

  edit(account: Account): void {
    this.editingId = account.id;
    this.accountForm.patchValue({
      code: account.code,
      name: account.name,
      type: account.type,
      description: account.description ?? '',
      parentId: account.parentId ?? ''
    });
  }

  reset(): void {
    this.editingId = undefined;
    this.error = undefined;
    this.accountForm.reset({ type: 'ASSET' });
  }

  remove(account: Account): void {
    if (!confirm(`Excluir conta ${account.code}?`)) {
      return;
    }
    this.accountsService.delete(account.id).subscribe({
      next: () => {
        this.accounts = this.accounts.filter((item) => item.id !== account.id);
      },
      error: (err) => {
        this.error = err?.error?.message ?? 'Não foi possível excluir a conta.';
      }
    });
  }

  submit(): void {
    if (this.accountForm.invalid) {
      this.accountForm.markAllAsTouched();
      return;
    }
    const raw = this.accountForm.getRawValue();
    const payload: AccountRequest = {
      ...raw,
      type: raw.type as AccountRequest['type'],
      parentId: raw.parentId ? raw.parentId : null
    };
    if (this.editingId) {
      this.accountsService.update(this.editingId, payload).subscribe({
        next: (updated) => {
          this.accounts = this.accounts.map((item) => item.id === updated.id ? updated : item);
          this.reset();
        },
        error: (err) => {
          this.error = err?.error?.message ?? 'Falha ao atualizar conta.';
        }
      });
    } else {
      this.accountsService.create(payload).subscribe({
        next: (created) => {
          this.accounts = [created, ...this.accounts];
          this.reset();
        },
        error: (err) => {
          this.error = err?.error?.message ?? 'Falha ao criar conta.';
        }
      });
    }
  }
}
