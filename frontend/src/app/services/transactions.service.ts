import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { FinancialTransaction, FinancialTransactionRequest } from '../models/transaction.model';
import { PagedResponse } from '../models/paged-response.model';

@Injectable({ providedIn: 'root' })
export class TransactionsService {
  private http = inject(HttpClient);

  list(page = 0, size = 20): Observable<PagedResponse<FinancialTransaction>> {
    const params = { page: page.toString(), size: size.toString() };
    return this.http.get<PagedResponse<FinancialTransaction>>('transactions', { params });
  }

  get(id: string): Observable<FinancialTransaction> {
    return this.http.get<FinancialTransaction>(`transactions/${id}`);
  }

  create(payload: FinancialTransactionRequest): Observable<FinancialTransaction> {
    return this.http.post<FinancialTransaction>('transactions', payload);
  }

  update(id: string, payload: FinancialTransactionRequest): Observable<FinancialTransaction> {
    return this.http.put<FinancialTransaction>(`transactions/${id}`, payload);
  }

  delete(id: string): Observable<void> {
    return this.http.delete<void>(`transactions/${id}`);
  }
}
