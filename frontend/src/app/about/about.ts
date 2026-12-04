import { Component, OnInit, inject, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { PortfolioApiService } from '../portfolio-api.service';
import type { AboutContent } from '../portfolio.models';

@Component({
  selector: 'portfolio-about',
  imports: [RouterLink],
  templateUrl: './about.html',
  styleUrl: './about.css',
})
export class AboutComponent implements OnInit {
  private readonly api = inject(PortfolioApiService);

  protected readonly about = signal<AboutContent | null>(null);
  protected readonly loading = signal(true);
  protected readonly loadError = signal('');

  ngOnInit(): void {
    this.loadAbout();
  }

  protected loadAbout(): void {
    this.loading.set(true);
    this.loadError.set('');
    this.api.getAbout().subscribe({
      next: (data) => {
        this.about.set(data);
        this.loading.set(false);
      },
      error: () => {
        this.loadError.set('About details could not be loaded. Please try again later.');
        this.loading.set(false);
      },
    });
  }
}
