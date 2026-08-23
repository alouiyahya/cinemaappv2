import { CommonModule } from '@angular/common';
import { Component, OnInit, inject, signal, computed } from '@angular/core';
import { RouterLink } from '@angular/router';
import { MatListModule } from '@angular/material/list';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { MatDividerModule } from '@angular/material/divider';

import { SeanceService } from '../../core/services/seance.service';
import { Seance } from '../../core/models/seance.model';

interface SeanceGroup {
  date: string;
  seances: Seance[];
}

@Component({
  selector: 'app-showtimes',
  standalone: true,
  imports: [CommonModule, RouterLink, MatListModule, MatProgressSpinnerModule, MatDividerModule],
  templateUrl: './showtimes.component.html',
  styleUrl: './showtimes.component.scss',
})
export class ShowtimesComponent implements OnInit {
  private seanceService = inject(SeanceService);

  loading = signal(true);
  seances = signal<Seance[]>([]);

  groups = computed<SeanceGroup[]>(() => {
    const byDate = new Map<string, Seance[]>();
    for (const s of this.seances()) {
      const list = byDate.get(s.dateProjection) ?? [];
      list.push(s);
      byDate.set(s.dateProjection, list);
    }
    return Array.from(byDate.entries()).map(([date, seances]) => ({ date, seances }));
  });

  ngOnInit(): void {
    this.seanceService.getAll().subscribe({
      next: (seances) => {
        this.seances.set(seances);
        this.loading.set(false);
      },
      error: () => this.loading.set(false),
    });
  }
}
