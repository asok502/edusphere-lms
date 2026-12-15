import { Component, inject } from '@angular/core';
import { LoadingService } from '../../../core/services/loading.service';

@Component({
  selector: 'app-loading-spinner',
  standalone: true,
  template: `
    @if (loading.isLoading()) {
      <div class="loading-bar-track">
        <div class="loading-bar-fill"></div>
      </div>
    }
  `,
  styleUrl: './loading-spinner.component.scss',
})
export class LoadingSpinnerComponent {
  protected readonly loading = inject(LoadingService);
}
