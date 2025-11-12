import { Component, OnInit, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { NonNullableFormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { PaymentsService } from '../../services/payments.service';
import { InvoicesService } from '../../services/invoices.service';
import { Invoice } from '../../models/invoice.model';
import { Payment, PaymentRequest } from '../../models/payment.model';

@Component({
  selector: 'app-payments-page',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule],
  templateUrl: './payments-page.component.html',
  styleUrls: ['./payments-page.component.css']
})
export class PaymentsPageComponent implements OnInit {
  private fb = inject(NonNullableFormBuilder);
  private paymentsService = inject(PaymentsService);
  private invoicesService = inject(InvoicesService);

  payments: Payment[] = [];
  invoices: Invoice[] = [];
  editingId?: string;
  error?: string;

  form = this.fb.group({
    invoiceId: ['', Validators.required],
    paymentDate: ['', Validators.required],
    amount: [0, [Validators.required, Validators.min(0.01)]],
    method: [''],
    reference: [''],
    notes: ['']
  });

  ngOnInit(): void {
    this.loadInvoices();
    this.loadPayments();
  }

  loadInvoices(): void {
    this.invoicesService.list(undefined, undefined, 0, 100).subscribe({
      next: (response) => (this.invoices = response.content),
      error: () => (this.error = 'Falha ao carregar faturas.')
    });
  }

  loadPayments(): void {
    this.paymentsService.list(undefined, 0, 50).subscribe({
      next: (response) => (this.payments = response.content),
      error: () => (this.error = 'Falha ao carregar pagamentos.')
    });
  }

  edit(payment: Payment): void {
    this.editingId = payment.id;
    this.form.patchValue({
      invoiceId: payment.invoiceId,
      paymentDate: payment.paymentDate,
      amount: payment.amount,
      method: payment.method,
      reference: payment.reference,
      notes: payment.notes
    });
  }

  reset(): void {
    this.editingId = undefined;
    this.form.reset();
  }

  submit(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    const raw = this.form.getRawValue();
    const payload: PaymentRequest = {
      ...raw,
      amount: Number(raw.amount)
    };
    const action = this.editingId
      ? this.paymentsService.update(this.editingId, payload)
      : this.paymentsService.create(payload);

    action.subscribe({
      next: (payment) => {
        if (this.editingId) {
          this.payments = this.payments.map((item) => item.id === payment.id ? payment : item);
        } else {
          this.payments = [payment, ...this.payments];
        }
        this.reset();
        this.loadInvoices();
      },
      error: (err) => {
        this.error = err?.error?.message ?? 'Falha ao salvar pagamento.';
      }
    });
  }

  delete(payment: Payment): void {
    if (!confirm(`Excluir pagamento ${payment.reference || ''}?`)) {
      return;
    }
    this.paymentsService.delete(payment.id).subscribe({
      next: () => {
        this.payments = this.payments.filter((item) => item.id !== payment.id);
        this.loadInvoices();
      },
      error: () => (this.error = 'Não foi possível excluir o pagamento.')
    });
  }
}
