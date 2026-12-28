import { HttpInterceptorFn, HttpRequest, HttpResponse, HttpEvent } from '@angular/common/http';
import { catchError } from 'rxjs/operators';
import { throwError } from 'rxjs';

export const apiInterceptor: HttpInterceptorFn = (req, next) => {
  // Get the base URL from environment or use localhost
  const gatewayUrl = 'http://localhost:8090';

  // If the request is relative (no protocol), prepend the gateway URL
  let url = req.url;
  if (!url.startsWith('http://') && !url.startsWith('https://')) {
    url = gatewayUrl + url;
    console.log('🔵 API Interceptor - Relative URL:', req.url, '→ Absolute URL:', url);
  }

  // Clone the request and set the URL with proper headers
  const clonedReq = req.clone({
    url: url,
    setHeaders: {
      'Content-Type': 'application/json',
      'Accept': 'application/json'
    }
  });

  console.log('🔵 API Request:', {
    method: clonedReq.method,
    url: clonedReq.url,
    headers: clonedReq.headers
  });

  return next(clonedReq).pipe(
    catchError((error) => {
      console.error('❌ API Error:', {
        url: error.url,
        status: error.status,
        statusText: error.statusText,
        message: error.message,
        error: error.error
      });
      return throwError(() => error);
    })
  );
};
