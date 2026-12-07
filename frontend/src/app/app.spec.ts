import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { provideRouter, Router } from '@angular/router';
import { App } from './app';
import { routes } from './app.routes';
import { AboutComponent } from './about/about';

describe('App', () => {
  let httpTesting: HttpTestingController;

  beforeEach(async () => {
    window.localStorage.removeItem('portfolio-theme');
    document.documentElement.removeAttribute('data-theme');

    await TestBed.configureTestingModule({
      imports: [App],
      providers: [provideHttpClient(), provideHttpClientTesting(), provideRouter(routes)],
    }).compileComponents();

    httpTesting = TestBed.inject(HttpTestingController);
  });

  afterEach(() => httpTesting.verify());

  it('loads the home route and displays portfolio content', async () => {
    const fixture = TestBed.createComponent(App);
    fixture.detectChanges();
    TestBed.inject(Router).initialNavigation();
    await fixture.whenStable();

    httpTesting.expectOne('/api/profile').flush({
      name: 'Orinea Tovhakale',
      title: 'Software Developer / Data Scientist',
      tagline: 'Building Technology. Understanding Data. Creating Impact.',
      biography: 'First paragraph.\n\nSecond paragraph.',
    });
    httpTesting.expectOne('/api/projects').flush([
      {
        name: 'ScottyUzi Clothing',
        description: 'Production e-commerce store.',
        role: 'E-commerce development',
        technologies: ['React', 'Vite'],
        contributions: ['Migrated media to Cloudflare R2'],
        liveUrl: 'https://www.scottyuzi.com',
      },
    ]);
    fixture.detectChanges();

    const element = fixture.nativeElement as HTMLElement;
    expect(element.textContent).toContain('Building with purpose.');
    expect(element.textContent).toContain('Orinea Tovhakale');
    expect(element.textContent).toContain('ScottyUzi Clothing');
    expect(element.textContent).toContain('Migrated media to Cloudflare R2');
  });

  it('persists theme changes', async () => {
    const fixture = TestBed.createComponent(App);
    fixture.detectChanges();
    TestBed.inject(Router).initialNavigation();
    await fixture.whenStable();
    httpTesting.expectOne('/api/profile').flush({
      name: 'Orinea Tovhakale',
      title: 'Software Developer / Data Scientist',
      tagline: 'Building Technology. Understanding Data. Creating Impact.',
      biography: 'First paragraph.',
    });
    httpTesting.expectOne('/api/projects').flush([]);
    fixture.detectChanges();

    const element = fixture.nativeElement as HTMLElement;
    const toggle = element.querySelector<HTMLButtonElement>('.theme-toggle')!;
    toggle.click();
    fixture.detectChanges();

    expect(document.documentElement.dataset['theme']).toBe('light');
    expect(window.localStorage.getItem('portfolio-theme')).toBe('light');
    expect(toggle.getAttribute('aria-pressed')).toBe('true');
  });

  it('renders education, experience, technologies, and the four story images', async () => {
    const fixture = TestBed.createComponent(AboutComponent);
    fixture.detectChanges();
    httpTesting.expectOne('/api/about').flush({
      summary: 'A software developer building useful products.',
      education: [
        {
          institution: 'Tshwane University of Technology',
          qualification: 'Computer Science',
          period: 'March 2021 – July 2025 (Graduated)',
          highlights: ['Top Academic Achievement: Object-Oriented Programming'],
          coursework: ['Database programming with Oracle, SQL, and PL/SQL'],
        },
        {
          institution: 'The Kings School',
          qualification: 'National Senior Certificate (Bachelor’s pass)',
          period: 'January 2015 – December 2020',
          highlights: ['Served as Head Boy'],
          coursework: [],
        },
      ],
      experience: [
        {
          title: 'Software Developer / Java Backend Developer',
          organisation: 'Geeks4Learning',
          period: 'April 2026 – Present',
          location: '',
          description: 'Building Java backend services.',
          highlights: ['Used Apache Kafka for event-driven communication'],
        },
        {
          title: 'Junior Software Developer',
          organisation: 'TechnoByteSolutions — Student Industry Project',
          period: 'March 2025 – June 2025',
          location: 'Pretoria, GP',
          description: 'Built Team Sync.',
          highlights: ['Added secure chat attachments'],
        },
        {
          title: 'Junior Software Engineer',
          organisation: 'Job Connect — Student Project',
          period: 'January 2025 – June 2025',
          location: 'Pretoria, GP',
          description: 'Built a cross-platform app.',
          highlights: ['Developed FastAPI REST endpoints'],
        },
      ],
      languages: ['Python', 'Java'],
      tools: ['Spring Boot', 'React', 'ChatGPT'],
    });
    fixture.detectChanges();

    const element = fixture.nativeElement as HTMLElement;
    expect(element.textContent).toContain('Tshwane University of Technology');
    expect(element.textContent).toContain('Database programming with Oracle, SQL, and PL/SQL');
    expect(element.textContent).toContain('The Kings School');
    expect(element.textContent).toContain('Geeks4Learning');
    expect(element.textContent).toContain('April 2026 – Present');
    expect(element.textContent).toContain('event-driven communication');
    expect(element.textContent).toContain('TechnoByteSolutions');
    expect(element.textContent).toContain('Job Connect');
    expect(element.textContent).toContain('Spring Boot');
    expect(element.textContent).toContain('Python');
    expect(element.querySelectorAll('.story-card').length).toBe(5);
    expect(
      Array.from(element.querySelectorAll('.story-image img')).map((image) =>
        image.getAttribute('src'),
      ),
    ).toEqual([
      'assets/about3.jpg',
      'assets/about.jpg',
      'assets/about4.jpg',
      'assets/about2.jpg',
      'assets/about3.jpg',
    ]);
  });
});
