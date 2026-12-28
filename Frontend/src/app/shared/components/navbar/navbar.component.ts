import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterModule, RouterLink } from '@angular/router';

@Component({
  selector: 'app-navbar',
  standalone: true,
  imports: [CommonModule, RouterModule, RouterLink],
  template: `
    <nav class="navbar">
      <div class="navbar-container">
        <div class="navbar-brand">
          <a routerLink="/">
            <h1>🎁 ZeroRebut - Dons</h1>
          </a>
        </div>
        
        <ul class="nav-menu">
          <li>
            <a routerLink="/home" routerLinkActive="active" [routerLinkActiveOptions]="{ exact: true }">
              <span class="icon">🏠</span> Accueil
            </a>
          </li>
          <li>
            <a routerLink="/dons" routerLinkActive="active" [routerLinkActiveOptions]="{ exact: true }">
              <span class="icon">📋</span> Tous les Dons
            </a>
          </li>
          <li>
            <a routerLink="/dons/new" routerLinkActive="active">
              <span class="icon">➕</span> Créer un Don
            </a>
          </li>
        </ul>
      </div>
    </nav>
  `,
  styles: [`
    .navbar {
      background-color: #2c3e50;
      color: white;
      padding: 0;
      box-shadow: 0 2px 10px rgba(0, 0, 0, 0.1);
      position: sticky;
      top: 0;
      z-index: 100;
    }

    .navbar-container {
      max-width: 1200px;
      margin: 0 auto;
      padding: 0 20px;
      display: flex;
      justify-content: space-between;
      align-items: center;
      height: 70px;
    }

    .navbar-brand a {
      text-decoration: none;
      color: white;
      display: flex;
      align-items: center;
    }

    .navbar-brand h1 {
      margin: 0;
      font-size: 24px;
      font-weight: 600;
    }

    .nav-menu {
      list-style: none;
      display: flex;
      gap: 30px;
      margin: 0;
      padding: 0;
    }

    .nav-menu li a {
      color: white;
      text-decoration: none;
      font-size: 16px;
      display: flex;
      align-items: center;
      gap: 8px;
      padding: 8px 12px;
      border-radius: 4px;
      transition: background-color 0.3s ease;
    }

    .nav-menu li a:hover {
      background-color: rgba(255, 255, 255, 0.1);
    }

    .nav-menu li a.active {
      background-color: #27ae60;
    }

    .icon {
      font-size: 18px;
    }

    @media (max-width: 768px) {
      .navbar-container {
        flex-direction: column;
        height: auto;
        padding: 10px 20px;
      }

      .nav-menu {
        gap: 15px;
        margin-top: 10px;
      }

      .navbar-brand h1 {
        font-size: 20px;
      }
    }
  `]
})
export class NavbarComponent {}
