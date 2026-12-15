import { Component, computed, input } from '@angular/core';

@Component({
  selector: 'app-progress-bar',
  standalone: true,
  template: `
    <div class="progress-track" [attr.aria-valuenow]="clampedPercent()" role="progressbar">
      <div class="progress-fill" [style.width.%]="clampedPercent()"></div>
    </div>
    @if (showLabel()) {
      <span class="progress-label">{{ clampedPercent() }}% complete</span>
    }
  `,
  styleUrl: './progress-bar.component.scss',
})
export class ProgressBarComponent {
  readonly percent = input<number>(0);
  readonly showLabel = input<boolean>(true);

  protected readonly clampedPercent = computed(() => Math.max(0, Math.min(100, Math.round(this.percent()))));
}
