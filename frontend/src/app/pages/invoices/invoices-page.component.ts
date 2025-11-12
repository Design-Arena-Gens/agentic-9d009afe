import { Component, OnInit, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { NonNullableFormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { InvoicesService } from '../../services/invoices.service';
import { Invoice, InvoiceRequest, InvoiceStatus, InvoiceType } from '../../models/invoice.model';

@Component({
  selector: 'app-invoices-page',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule],
  templateUrl: './invoices-page.component.html',
  styleUrls: ['./invoices-page.component.css']
})
export class InvoicesPageComponent implements OnInit {
  private fb = inject(NonNullableFormBuilder);
  private invoicesService = inject(InvoicesService);

  invoices: Invoice[] = [];
  editingId?: string;
  error?: string;

  invoiceForm = this.fb.group({
    invoiceNumber: ['', Validators.required],
    type: ['ACCOUNTS_RECEIVABLE' as InvoiceType, Validators.required],
    issueDate: ['', Validators.required],
    dueDate: ['', Validators.required],
    customerName: [''],
    vendorName: [''],
    amount: [0, [Validators.required, Validators.min(0)]],
    status: ['DRAFT' as InvoiceStatus, Validators.required],
    description: ['']
  });

  ngOnInit(): void {
    this.loadInvoices();
  }

  loadInvoices(): void {
    this.invoicesService.list(undefined, undefined, 0, 50).subscribe({
      next: (response) => (this.invoices = response.content),
      error: () => (this.error = 'Não foi possível carregar as faturas.')
    });
  }

  edit(invoice: Invoice): void {
    this.editingId = invoice.id;
    this.invoiceForm.patchValue({
      invoiceNumber: invoice.invoiceNumber,
      type: invoice.type,
      issueDate: invoice.issueDate,
      dueDate: invoice.dueDate,
      customerName: invoice.customerName,
      vendorName: invoice.vendorName,
      amount: invoice.amount,
      status: invoice.status,
      description: invoice.description
    });
  }

  reset(): void {
    this.editingId = undefined;
    this.invoiceForm.reset({
      type: 'ACCOUNTS_RECEIVABLE',
      status: 'DRAFT'
    });
  }

  submit(): void {
    if (this.invoiceForm.invalid) {
      this.invoiceForm.markAllAsTouched();
      return;
    }
    const raw = this.invoiceForm.getRawValue();
    const payload: InvoiceRequest = {
      ...raw,
      type: raw.type as InvoiceType,
      status: raw.status as InvoiceStatus,
      amount: Number(raw.amount)
    };
    const action = this.editingId
      ? this.invoicesService.update(this.editingId, payload)
      : this.invoicesService.create(payload);

    action.subscribe({
      next: (invoice) => {
        if (this.editingId) {
          this.invoices = this.invoices.map((item) => item.id === invoice.id ? invoice : item);
        } else {
          this.invoices = [invoice, ...this.invoices];
        }
        this.reset();
      },
      error: (err) => {
        this.error = err?.error?.message ?? 'Falha ao salvar fatura.';
      }
    });
  }

  delete(invoice: Invoice): void {
    if (!confirm(`Excluir fatura ${invoice.invoiceNumber}?`)) {
      return;
    }
    this.invoicesService.delete(invoice.id).subscribe({
      next: () => {
        this.invoices = this.invoices.filter((item) => item.id !== invoice.id);
      },
      error: () => (this.error = 'Não foi possível excluir a fatura.')
    });
  }

  statusBadge(status: InvoiceStatus): string {
    switch (status) {
      case 'PAID':
        return 'badge success';
      case 'PARTIALLY_PAID':
      case 'OVERDUE':
        return 'badge warning';
      case 'CANCELLED':
        return 'badge danger';
      default:
        return 'badge';
    }
  }
}
