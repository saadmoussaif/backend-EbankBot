import { Component, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { AsyncPipe, DatePipe, CurrencyPipe } from '@angular/common';
import { Account, AccountListState, RequestStatus } from '../model/account.model';
import { catchError, map, Observable, of } from 'rxjs';
import { LoadingService } from '../services/loading';

@Component({
  selector: 'app-accounts',
  imports: [
    AsyncPipe,
    DatePipe,
    CurrencyPipe
  ],
  templateUrl: './accounts.html',
  styleUrl: './accounts.css',
})
export class Accounts {
  private http = inject(HttpClient);
  public loadService = inject(LoadingService);

  accounts$: Observable<AccountListState> = this.http
    .get<Account[]>('http://localhost:9999/EBANK-SERVICE/accounts')
    .pipe(
      map(resp => ({ accounts: resp, status: RequestStatus.SUCCESS })),
      catchError(err => of({ status: RequestStatus.ERROR, errorMessage: err?.statusText ?? 'Error' }))
    );

  protected readonly RequestStatus = RequestStatus;

  // ✅ trackBy stable => animation + perf
  trackById = (_: number, acc: Account) => acc.id;

  // ✅ petit label pour badge
  typeBadgeClass(type: string) {
    const t = (type || '').toLowerCase();
    if (t.includes('current')) return 'badge-current';
    if (t.includes('saving')) return 'badge-saving';
    return 'badge-default';
  }
}
