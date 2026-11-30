import { DatePipe, DecimalPipe } from '@angular/common';
import { AfterViewInit, Component, ElementRef, OnDestroy, ViewChild, inject, signal } from '@angular/core';
import { Chart, registerables } from 'chart.js';
import { Subscription } from 'rxjs';
import { WindowStats } from '../../models/analytics.model';
import { AnalyticsService } from '../../services/analytics.service';

Chart.register(...registerables);

@Component({
  selector: 'app-analytics',
  imports: [DatePipe, DecimalPipe],
  templateUrl: './analytics.html',
})
export class Analytics implements AfterViewInit, OnDestroy {
  private readonly analyticsService = inject(AnalyticsService);

  @ViewChild('chartCanvas') private chartCanvas!: ElementRef<HTMLCanvasElement>;

  protected readonly windows = signal<WindowStats[]>([]);
  protected readonly errorMessage = signal('');

  private chart?: Chart;
  private subscription?: Subscription;

  ngAfterViewInit() {
    this.chart = new Chart(this.chartCanvas.nativeElement, {
      type: 'bar',
      data: {
        labels: [],
        datasets: [
          { type: 'bar', label: 'Nombre de commandes', data: [], yAxisID: 'count', backgroundColor: '#212529', maxBarThickness: 48 },
          { type: 'line', label: 'Total (MAD)', data: [], yAxisID: 'total', borderColor: '#198754', tension: 0.3 },
        ],
      },
      options: {
        animation: false,
        scales: {
          count: { position: 'left', beginAtZero: true, ticks: { precision: 0 } },
          total: { position: 'right', beginAtZero: true, grid: { drawOnChartArea: false } },
        },
      },
    });

    this.subscription = this.analyticsService.watchWindows().subscribe({
      next: (windows) => this.refresh(windows),
      error: () => this.errorMessage.set('Flux analytique indisponible.'),
    });
  }

  ngOnDestroy() {
    this.subscription?.unsubscribe();
    this.chart?.destroy();
  }

  private refresh(windows: WindowStats[]) {
    this.errorMessage.set('');
    this.windows.set([...windows].reverse());
    if (!this.chart) {
      return;
    }
    this.chart.data.labels = windows.map((window) => new Date(window.windowStart).toLocaleTimeString());
    this.chart.data.datasets[0].data = windows.map((window) => window.count);
    this.chart.data.datasets[1].data = windows.map((window) => window.total);
    this.chart.update();
  }
}
