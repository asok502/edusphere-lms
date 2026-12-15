import { Injectable, signal } from '@angular/core';

/**
 * Tracks the number of HTTP requests currently in flight so the global
 * spinner can be shown/hidden regardless of how many calls overlap.
 */
@Injectable({ providedIn: 'root' })
export class LoadingService {
  private activeRequests = 0;
  readonly isLoading = signal(false);

  start(): void {
    this.activeRequests++;
    this.isLoading.set(true);
  }

  stop(): void {
    this.activeRequests = Math.max(0, this.activeRequests - 1);
    if (this.activeRequests === 0) {
      this.isLoading.set(false);
    }
  }
}
