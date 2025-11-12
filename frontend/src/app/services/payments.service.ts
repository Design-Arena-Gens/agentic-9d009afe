import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Payment, PaymentRequest } from '../models/payment.model';
import { PagedResponse } from '../models/paged-response.model';

@Injectable({ providedIn: 'root' })
export class PaymentsService {
  private http = inject(HttpClient);

  list(invoiceId?: string, page = 0, size = 20): Observable<PagedResponse<Payment>> {
    const params: Record<string, string> = { page: page.toString(), size: size.toString() };
    if (invoiceId) {
      params['invoiceId'] = invoiceId;
    }
    return this.http.get<PagedResponse<Payment>>('payments', { params });
  }

  get(id: string): Observable<Payment> {
    return this.http.get<Payment>(`payments/${id}`);
  }

  create(payload: PaymentRequest): Observable<Payment> {
    return this.http.post<Payment>('payments', payload);
  }

  update(id: string, payload: PaymentRequest): Observable<Payment> {
    return this.http.put<Payment>(`payments/${id}`, payload);
  }

  delete(id: string): Observable<void> {
    return this.http.delete<void>(`payments/${id}`);
  }
}
