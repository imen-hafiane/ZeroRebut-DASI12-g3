import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterModule } from '@angular/router';

@Component({
  selector: 'app-home',
  standalone: true,
  imports: [CommonModule, RouterModule],
  template: `
    <div class="home-container">
      <div class="hero">
        <h1>🎁 Bienvenue sur ZeroRebut - Gestion des Dons</h1>
        <p class="subtitle">Plateforme de gestion et de partage des dons alimentaires et non-alimentaires</p>
      </div>

      <div class="features-grid">
        <div class="feature-card">
          <div class="feature-icon">📋</div>
          <h2>Consulter les Dons</h2>
          <p>Explorez tous les dons disponibles et trouvez ce dont vous avez besoin.</p>
          <a routerLink="/dons" class="btn btn-primary">Voir les Dons</a>
        </div>

        <div class="feature-card">
          <div class="feature-icon">➕</div>
          <h2>Créer un Don</h2>
          <p>Proposez un don pour aider d'autres personnes dans le besoin.</p>
          <a routerLink="/dons/new" class="btn btn-primary">Créer un Don</a>
        </div>

        <div class="feature-card">
          <div class="feature-icon">🔍</div>
          <h2>Filtrer</h2>
          <p>Filtrez par type, statut ou cherchez un don spécifique.</p>
          <a routerLink="/dons" class="btn btn-primary">Accéder aux Filtres</a>
        </div>
      </div>

      <div class="stats-section">
        <h2>À Propos de ZeroRebut</h2>
        <div class="stats-grid">
          <div class="stat-item">
            <div class="stat-number">🌍</div>
            <p>Plateforme mondiale</p>
          </div>
          <div class="stat-item">
            <div class="stat-number">👥</div>
            <p>Communauté active</p>
          </div>
          <div class="stat-item">
            <div class="stat-number">📦</div>
            <p>Dons vérifiés</p>
          </div>
          <div class="stat-item">
            <div class="stat-number">🤝</div>
            <p>Partage équitable</p>
          </div>
        </div>
      </div>

      <div class="info-section">
        <h2>Comment ça marche ?</h2>
        <div class="steps">
          <div class="step">
            <span class="step-number">1</span>
            <div>
              <h3>Consulter</h3>
              <p>Parcourez les dons disponibles via la liste</p>
            </div>
          </div>
          <div class="step">
            <span class="step-number">2</span>
            <div>
              <h3>Filtrer</h3>
              <p>Filtrez par type, statut ou autres critères</p>
            </div>
          </div>
          <div class="step">
            <span class="step-number">3</span>
            <div>
              <h3>Créer</h3>
              <p>Proposez vos propres dons facilement</p>
            </div>
          </div>
          <div class="step">
            <span class="step-number">4</span>
            <div>
              <h3>Gérer</h3>
              <p>Suivez et gérez vos dons</p>
            </div>
          </div>
        </div>
      </div>
    </div>
  `,
  styles: [`
    .home-container {
      max-width: 1200px;
      margin: 0 auto;
    }

    .hero {
      text-align: center;
      padding: 60px 20px;
      background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
      color: white;
      border-radius: 10px;
      margin-bottom: 40px;
    }

    .hero h1 {
      margin: 0 0 15px 0;
      font-size: 42px;
      font-weight: bold;
    }

    .subtitle {
      font-size: 18px;
      margin: 0;
      opacity: 0.95;
    }

    .features-grid {
      display: grid;
      grid-template-columns: repeat(auto-fit, minmax(300px, 1fr));
      gap: 30px;
      margin-bottom: 60px;
    }

    .feature-card {
      background: white;
      padding: 30px;
      border-radius: 10px;
      box-shadow: 0 2px 10px rgba(0, 0, 0, 0.1);
      text-align: center;
      transition: transform 0.3s ease;
    }

    .feature-card:hover {
      transform: translateY(-5px);
    }

    .feature-icon {
      font-size: 48px;
      margin-bottom: 15px;
    }

    .feature-card h2 {
      margin: 15px 0;
      color: #2c3e50;
    }

    .feature-card p {
      color: #7f8c8d;
      margin-bottom: 20px;
      line-height: 1.6;
    }

    .btn {
      display: inline-block;
      padding: 10px 25px;
      border-radius: 5px;
      text-decoration: none;
      font-weight: 600;
      transition: background-color 0.3s ease;
    }

    .btn-primary {
      background-color: #667eea;
      color: white;
    }

    .btn-primary:hover {
      background-color: #764ba2;
    }

    .stats-section {
      background-color: #f8f9fa;
      padding: 40px;
      border-radius: 10px;
      margin-bottom: 60px;
    }

    .stats-section h2 {
      text-align: center;
      color: #2c3e50;
      margin-bottom: 30px;
    }

    .stats-grid {
      display: grid;
      grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
      gap: 20px;
    }

    .stat-item {
      text-align: center;
      padding: 20px;
      background: white;
      border-radius: 8px;
    }

    .stat-number {
      font-size: 40px;
      display: block;
      margin-bottom: 10px;
    }

    .stat-item p {
      color: #2c3e50;
      font-weight: 600;
    }

    .info-section {
      margin-bottom: 60px;
    }

    .info-section h2 {
      color: #2c3e50;
      text-align: center;
      margin-bottom: 40px;
    }

    .steps {
      display: grid;
      grid-template-columns: repeat(auto-fit, minmax(250px, 1fr));
      gap: 20px;
    }

    .step {
      display: flex;
      gap: 15px;
      padding: 20px;
      background: white;
      border-radius: 8px;
      box-shadow: 0 1px 3px rgba(0, 0, 0, 0.1);
    }

    .step-number {
      background-color: #667eea;
      color: white;
      width: 40px;
      height: 40px;
      display: flex;
      align-items: center;
      justify-content: center;
      border-radius: 50%;
      font-weight: bold;
      flex-shrink: 0;
    }

    .step h3 {
      margin: 0 0 10px 0;
      color: #2c3e50;
    }

    .step p {
      margin: 0;
      color: #7f8c8d;
      font-size: 14px;
    }

    @media (max-width: 768px) {
      .hero h1 {
        font-size: 28px;
      }

      .subtitle {
        font-size: 16px;
      }

      .features-grid,
      .stats-grid,
      .steps {
        grid-template-columns: 1fr;
      }
    }
  `]
})
export class HomeComponent {}
