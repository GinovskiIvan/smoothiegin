import { Component, HostListener, OnInit, inject, signal } from '@angular/core';
import { Router, RouterLink, RouterLinkActive } from '@angular/router';
import { Logo } from '../components/logo/logo';
import { Auth } from '../services/auth';
import { Favorites } from '../services/favorites';

@Component({
  selector: 'app-header',
  standalone: true,
  imports: [RouterLink, RouterLinkActive, Logo],
  templateUrl: './header.html',
  styleUrl: './header.scss',
})
export class Header implements OnInit {
  private readonly auth = inject(Auth);
  private readonly favorites = inject(Favorites);
  private readonly router = inject(Router);

  menuOpen = false;
  accountOpen = false;
  readonly user = this.auth.user;
  readonly loggedIn = this.auth.isLoggedIn;

  ngOnInit(): void {
    if (this.auth.isLoggedIn()) {
      this.favorites.ensureLoaded().subscribe({ error: () => undefined });
    }
  }

  toggleAccount(event: Event): void {
    event.stopPropagation();
    this.accountOpen = !this.accountOpen;
  }

  logout(): void {
    this.auth.logout();
    this.favorites.reset();
    this.accountOpen = false;
    this.menuOpen = false;
    void this.router.navigateByUrl('/');
  }

  closeMenus(): void {
    this.menuOpen = false;
    this.accountOpen = false;
  }

  @HostListener('document:click')
  onDocumentClick(): void {
    this.accountOpen = false;
  }
}
