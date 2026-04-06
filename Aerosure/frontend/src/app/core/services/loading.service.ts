import { Injectable, signal, computed } from '@angular/core';

@Injectable({
  providedIn: 'root'
})
export class LoadingService {
  private activeRequests = 0;
  private _isLoading = signal<boolean>(false);
  
  // Public readonly view of the loading state
  public isLoading = this._isLoading.asReadonly();

  show() {
    this.activeRequests++;
    if (this.activeRequests === 1) {
      // Use setTimeout to avoid ExpressionChangedAfterItHasBeenCheckedError
      // by pushing the state change to the next event loop tick.
      setTimeout(() => this._isLoading.set(true), 0);
    }
  }

  hide() {
    this.activeRequests--;
    if (this.activeRequests <= 0) {
      this.activeRequests = 0;
      setTimeout(() => this._isLoading.set(false), 0);
    }
  }
}
