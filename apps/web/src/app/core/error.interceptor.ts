import { HttpErrorResponse, HttpInterceptorFn } from '@angular/common/http';
import { inject } from '@angular/core';
import { catchError, throwError } from 'rxjs';
import { NoticeStore } from './notice.store';

export const errorInterceptor: HttpInterceptorFn = (req, next) => {
  const notices = inject(NoticeStore);
  return next(req).pipe(
    catchError((err: HttpErrorResponse) => {
      if (!req.url.includes('/auth/providers') && !req.url.endsWith('/me')) {
        notices.show(detailOf(err));
      }
      return throwError(() => err);
    }),
  );
};

function detailOf(err: HttpErrorResponse): string {
  const body = err.error;
  if (body && typeof body === 'object' && typeof body.detail === 'string' && body.detail.trim()) {
    return body.detail;
  }
  if (err.status === 403) {
    return 'Acesso negado para esta ação com o perfil atual.';
  }
  if (err.status === 0) {
    return 'Não foi possível falar com a API.';
  }
  return 'Não foi possível concluir a operação.';
}
