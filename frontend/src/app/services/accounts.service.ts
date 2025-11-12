import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Account, AccountRequest } from '../models/account.model';
import { PagedResponse } from '../models/paged-response.model';

@Injectable({ providedIn: 'root' })
export class AccountsService {
  private http = inject(HttpClient);

  list(query = '', page = 0, size = 20): Observable<PagedResponse<Account>> {
    const params: Record<string, string> = { page: page.toString(), size: size.toString() };
    if (query) {
      params['q'] = query;
    }
    return this.http.get<PagedResponse<Account>>('accounts', { params });
  }

  get(id: string): Observable<Account> {
    return this.http.get<Account>(`accounts/${id}`);
  }

  create(payload: AccountRequest): Observable<Account> {
    return this.http.post<Account>('accounts', payload);
  }

  update(id: string, payload: AccountRequest): Observable<Account> {
    return this.http.put<Account>(`accounts/${id}`, payload);
  }

  delete(id: string): Observable<void> {
    return this.http.delete<void>(`accounts/${id}`);
  }
}
