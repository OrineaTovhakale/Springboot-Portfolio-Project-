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

  it('shows an explicit message when the about endpoint is unavailable', async () => {
    const fixture = TestBed.createComponent(AboutComponent);
    fixture.detectChanges();
    httpTesting.expectOne('/api/about').flush({}, { status: 404, statusText: 'Not Found' });
    fixture.detectChanges();

    expect((fixture.nativeElement as HTMLElement).querySelector('[role="alert"]')?.textContent)
      .toContain('About details could not be loaded');
  });
});
