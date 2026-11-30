import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../environments/environment';
import { WindowStats } from '../models/analytics.model';
import { AuthService } from './auth.service';

@Injectable({ providedIn: 'root' })
export class AnalyticsService {
  private readonly authService = inject(AuthService);
  private readonly streamUrl = `${environment.apiUrl}/analytics/stream`;

  watchWindows(): Observable<WindowStats[]> {
    return new Observable<WindowStats[]>((subscriber) => {
      const controller = new AbortController();

      const run = async () => {
        const token = await this.authService.accessToken();
        const response = await fetch(this.streamUrl, {
          headers: { Authorization: `Bearer ${token}`, Accept: 'text/event-stream' },
          signal: controller.signal,
        });
        if (!response.ok || !response.body) {
          throw new Error(`Analytics stream failed with status ${response.status}`);
        }
        const reader = response.body.getReader();
        const decoder = new TextDecoder();
        let buffer = '';
        while (true) {
          const { done, value } = await reader.read();
          if (done) {
            break;
          }
          buffer += decoder.decode(value, { stream: true });
          const blocks = buffer.split('\n\n');
          buffer = blocks.pop() ?? '';
          for (const block of blocks) {
            const data = block
              .split('\n')
              .filter((line) => line.startsWith('data:'))
              .map((line) => line.slice(5).trim())
              .join('');
            if (data) {
              subscriber.next(JSON.parse(data) as WindowStats[]);
            }
          }
        }
        subscriber.complete();
      };

      run().catch((error) => {
        if (!controller.signal.aborted) {
          subscriber.error(error);
        }
      });

      return () => controller.abort();
    });
  }
}
