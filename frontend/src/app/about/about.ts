import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import {
  AfterViewInit,
  Component,
  DestroyRef,
  ElementRef,
  OnInit,
  QueryList,
  ViewChildren,
  inject,
  signal,
} from '@angular/core';
import { RouterLink } from '@angular/router';
import { startWith } from 'rxjs';
import { PortfolioApiService } from '../portfolio-api.service';
import type { AboutContent, AboutEducation, AboutExperience } from '../portfolio.models';

interface StorySection {
  kind: string;
  title: string;
  organisation: string;
  period: string;
  location?: string;
  description?: string;
  highlights: string[];
  coursework?: string[];
  image: string;
  imageAlt: string;
}

@Component({
  selector: 'portfolio-about',
  imports: [RouterLink],
  templateUrl: './about.html',
  styleUrl: './about.css',
})
export class AboutComponent implements OnInit, AfterViewInit {
  private readonly api = inject(PortfolioApiService);
  private readonly destroyRef = inject(DestroyRef);

  protected readonly about = signal<AboutContent | null>(null);
  protected readonly loading = signal(true);
  protected readonly loadError = signal('');
  protected readonly storySections = signal<StorySection[]>([]);

  @ViewChildren('storyCard') private storyCards!: QueryList<ElementRef<HTMLElement>>;
  private revealObserver?: IntersectionObserver;

  ngOnInit(): void {
    this.loadAbout();
  }

  ngAfterViewInit(): void {
    this.storyCards.changes
      .pipe(startWith(this.storyCards), takeUntilDestroyed(this.destroyRef))
      .subscribe(() => this.observeStoryCards());
  }

  protected loadAbout(): void {
    this.loading.set(true);
    this.loadError.set('');
    this.api.getAbout().subscribe({
      next: (data) => {
        this.about.set(data);
        this.storySections.set(this.buildStorySections(data));
        this.loading.set(false);
      },
      error: () => {
        this.loadError.set('About details could not be loaded. Please try again later.');
        this.loading.set(false);
      },
    });
  }

  private buildStorySections(data: AboutContent): StorySection[] {
    const educationSections = data.education.map((item) => this.educationStory(item));
    const experienceSections = data.experience.map((item) => this.experienceStory(item));
    const sections = [...educationSections, ...experienceSections];
    const imageOrder = [
      'assets/about3.jpg',
      'assets/about.jpg',
      'assets/about4.jpg',
      'assets/about2.jpg',
      'assets/about3.jpg',
    ];
    return sections.map((section, index) => ({ ...section, image: imageOrder[index] }));
  }

  private educationStory(item: AboutEducation): StorySection {
    const isUniversity = item.institution === 'Tshwane University of Technology';
    return {
      kind: isUniversity ? 'THE FOUNDATION' : 'THE BEGINNING',
      title: item.qualification,
      organisation: item.institution,
      period: item.period,
      highlights: item.highlights,
      coursework: item.coursework,
      image: '',
      imageAlt: `${item.institution} — a moment from my education`,
    };
  }

  private experienceStory(item: AboutExperience): StorySection {
    return {
      kind:
        item.organisation === 'Geeks4Learning'
          ? 'BUILDING BACKEND SYSTEMS'
          : 'MAKING CONNECTIONS',
      title: item.title,
      organisation: item.organisation,
      period: item.period,
      location: item.location,
      description: item.description,
      highlights: item.highlights,
      image: '',
      imageAlt: `${item.organisation} — a moment from my work`,
    };
  }

  private observeStoryCards(): void {
    this.revealObserver?.disconnect();
    const cards = this.storyCards.toArray().map(({ nativeElement }) => nativeElement);
    if (typeof IntersectionObserver === 'undefined') {
      cards.forEach((card) => card.classList.add('is-visible'));
      return;
    }

    this.revealObserver = new IntersectionObserver(
      (entries, observer) => {
        for (const entry of entries) {
          if (entry.isIntersecting) {
            entry.target.classList.add('is-visible');
            observer.unobserve(entry.target);
          }
        }
      },
      { threshold: 0.15 },
    );
    cards.forEach((card) => this.revealObserver?.observe(card));
    this.destroyRef.onDestroy(() => this.revealObserver?.disconnect());
  }
}
