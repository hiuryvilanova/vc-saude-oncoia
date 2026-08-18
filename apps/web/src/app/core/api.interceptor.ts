import { HttpInterceptorFn } from '@angular/common/http';
import { inject } from '@angular/core';
import { AuthService } from './auth.service';
import { TenantStore } from './tenant.store';

export const apiInterceptor: HttpInterceptorFn = (req, next) => {
  const auth = inject(AuthService);
  const tenant = inject(TenantStore);
  const headers: Record<string, string> = {};
  const token = auth.token();
  if (token) {
    headers['Authorization'] = `Bearer ${token}`;
  }
  const org = tenant.organizationId();
  if (org) {
    headers['X-Organization-Id'] = org;
  }
  return next(req.clone({ setHeaders: headers }));
};
