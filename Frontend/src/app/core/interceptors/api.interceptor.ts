import { HttpInterceptorFn, HttpRequest, HttpResponse } from '@angular/common/http';
import { inject } from '@angular/core';
import { tap } from 'rxjs/operators';

export const apiInterceptor: HttpInterceptorFn = (req, next) => {
  // Get the base URL from environment or use localhost
  const gatewayUrl = 'http://localhost:8080';

  // If the request is relative (no protocol), prepend the gateway URL
  let url = req.url;
  if (!url.startsWith('http://') && !url.startsWith('https://')) {
    url = gatewayUrl + url;
  }

  // Clone the request and set the URL
  const clonedReq = req.clone({
    url: url,
    setHeaders: {
      'Content-Type': 'application/json',
    }
  });

  return next(clonedReq).pipe(
    tap(
      (event) => {
        if (event instanceof HttpResponse) {
          console.log('API Response:', event.url, event.status);
        }
      },
      (error) => {
        console.error('API Error:', error.url, error.status, error.message);
      }
    )
  );
};
