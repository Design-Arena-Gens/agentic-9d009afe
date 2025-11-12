import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Invoice, InvoiceRequest, InvoiceStatus, InvoiceType } from '../models/invoice.model';
import { PagedResponse } from '../models/paged-response.model';

@Injectable({ providedIn: 'root' })
export class InvoicesService {
  private http = inject(HttpClient);

  list(type?: InvoiceType, status?: InvoiceStatus, page = 0, size = 20): Observable<PagedResponse<Invoice>> {
    const params: Record<string, string> = {
      page: page.toString(),
      size: size.toString()
    };
    if (type) {
      params['type'] = type;
    }
    if (status) {
      params['status'] = status;
    }
    return this.http.get<PagedResponse<Invoice>>('invoices', { params });
  }

  get(id: string): Observable<Invoice> {
    return this.http.get<Invoice>(`invoices/${id}`);
  }

  create(payload: InvoiceRequest): Observable<Invoice> {
    return this.http.post<Invoice>('invoices', payload);
  }

  update(id: string, payload: InvoiceRequest): Observable<Invoice> {
    return this.http.put<Invoice>(`invoices/${id}`, payload);
  }

  delete(id: string): Observable<void> {
    return this.http.delete<void>(`invoices/${id}`);
  }
}
