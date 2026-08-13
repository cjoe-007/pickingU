import { Injectable } from '@angular/core';

type Theme = 'light' | 'dark';
const KEY = 'picku_theme';

@Injectable({ providedIn: 'root' })
export class ThemeService {

  init(): void {
    this.apply(this.current);
  }

  get current(): Theme {
    return (localStorage.getItem(KEY) as Theme) || 'light';
  }

  toggle(): void {
    this.set(this.current === 'dark' ? 'light' : 'dark');
  }

  set(theme: Theme): void {
    localStorage.setItem(KEY, theme);
    this.apply(theme);
  }

  private apply(theme: Theme): void {
    document.documentElement.setAttribute('data-theme', theme);
  }
}
