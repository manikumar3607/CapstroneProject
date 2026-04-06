import { HttpInterceptorFn, HttpErrorResponse } from '@angular/common/http';
import { catchError, throwError } from 'rxjs';
import { inject } from '@angular/core';

export const errorInterceptor: HttpInterceptorFn = (req, next) => {
  return next(req).pipe(
    catchError((error: HttpErrorResponse) => {
      let errorMessage = 'An unknown error occurred!';
      
      if (error.error instanceof ErrorEvent) {
        // Client-side error
        errorMessage = `Error: ${error.error.message}`;
      } else {
        // Server-side error
        // Prefer the structured 'message' from our GlobalExceptionHandler
        errorMessage = error.error?.message || error.message || errorMessage;
      }
      
      // In a real app, we'd use a ToastService here. 
      // For now, we'll log it and the components will handle display if needed.
      console.error('API Error:', errorMessage);
      
      return throwError(() => new Error(errorMessage));
    })
  );
};
