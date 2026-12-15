import { AfterViewInit, Component, ElementRef, OnChanges, OnDestroy, SimpleChanges, ViewChild, input } from '@angular/core';
import { Chart, ChartConfiguration, ChartType, registerables } from 'chart.js';

Chart.register(...registerables);

/**
 * Minimal Chart.js wrapper -- avoids pulling in ng2-charts just for two
 * chart types. Re-creates the chart instance whenever config changes since
 * the instructor dashboard only swaps data a handful of times per session.
 */
@Component({
  selector: 'app-chart',
  standalone: true,
  template: `<canvas #canvasRef></canvas>`,
  styleUrl: './chart.component.scss',
})
export class ChartComponent implements AfterViewInit, OnChanges, OnDestroy {
  @ViewChild('canvasRef', { static: true }) private canvasRef!: ElementRef<HTMLCanvasElement>;

  readonly type = input.required<ChartType>();
  readonly data = input.required<ChartConfiguration['data']>();
  readonly options = input<ChartConfiguration['options']>({});

  private chartInstance: Chart | null = null;

  ngAfterViewInit(): void {
    this.renderChart();
  }

  ngOnChanges(changes: SimpleChanges): void {
    if (!changes['data'] && !changes['type']) {
      return;
    }
    // Skip the initial change -- ngAfterViewInit handles first render once
    // the canvas element actually exists in the DOM.
    if (this.chartInstance) {
      this.renderChart();
    }
  }

  ngOnDestroy(): void {
    this.chartInstance?.destroy();
  }

  private renderChart(): void {
    this.chartInstance?.destroy();
    this.chartInstance = new Chart(this.canvasRef.nativeElement, {
      type: this.type(),
      data: this.data(),
      options: this.options(),
    });
  }
}
