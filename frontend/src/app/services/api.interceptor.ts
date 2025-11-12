import { HttpInterceptorFn } from '@angular/common/http';
import { environment } from '../../environments/environment';

export const apiInterceptor: HttpInterceptorFn = (req, next) => {
  const isAbsolute = /^https?:\/\//i.test(req.url);
  const apiReq = isAbsolute ? req : req.clone({
    url: `${environment.apiUrl}/${req.url.replace(/^\//, '')}`
  });
  return next(apiReq);
};
