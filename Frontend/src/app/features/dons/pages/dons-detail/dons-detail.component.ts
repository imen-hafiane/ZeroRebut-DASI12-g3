import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterModule, ActivatedRoute, Router } from '@angular/router';
import { DonsService } from '../../../../core/services/dons.service';
import { Don } from '../../../../core/models/don.model';

@Component({
  selector: 'app-dons-detail',
  standalone: true,
  imports: [CommonModule, RouterModule],
  template: `
    <div class="detail-container">
      <div class="header">
        <button class="btn btn-secondary" (click)="goBack()">← Retour</button>
      </div>

      <div *ngIf="loading" class="loading">
        <p>⏳ Chargement du don...</p>
      </div>

      <div *ngIf="error" class="error-message">
        <p>❌ {{ error }}</p>
        <button class="btn btn-secondary" (click)="loadDon()">Réessayer</button>
      </div>

      <div *ngIf="!loading && !error && don" class="detail-content">
        <!-- Don Header -->
        <div class="don-header">
          <div class="header-title">
            <h1>{{ don.titre }}</h1>
            <span class="badge" [ngClass]="'badge-' + don.statut.toLowerCase()">
              {{ don.statut }}
            </span>
          </div>
          <p class="description">{{ don.description }}</p>
        </div>

        <!-- Don Details Grid -->
        <div class="details-grid">
          <!-- Basic Information -->
          <div class="detail-section">
            <h2>📦 Informations Générales</h2>
            <div class="detail-items">
              <div class="detail-item">
                <span class="label">Titre:</span>
                <span class="value">{{ don.titre }}</span>
              </div>
              <div class="detail-item">
                <span class="label">Type:</span>
                <span class="value">{{ don.typeDon }}</span>
              </div>
              <div class="detail-item">
                <span class="label">Quantité:</span>
                <span class="value">{{ don.quantite }} {{ don.unite }}</span>
              </div>
              <div class="detail-item">
                <span class="label">Statut:</span>
                <span class="value">
                  <span class="badge" [ngClass]="'badge-' + don.statut.toLowerCase()">
                    {{ don.statut }}
                  </span>
                </span>
              </div>
            </div>
          </div>

          <!-- Donor Information -->
          <div class="detail-section">
            <h2>👤 Informations du Donateur</h2>
            <div class="detail-items">
              <div class="detail-item">
                <span class="label">Nom:</span>
                <span class="value">{{ don.donateurNom }}</span>
              </div>
              <div class="detail-item" *ngIf="don.adresseCollecte">
                <span class="label">Adresse Collecte:</span>
                <span class="value">{{ don.adresseCollecte }}</span>
              </div>
            </div>
          </div>

          <!-- Reservation Information -->
          <div class="detail-section" *ngIf="don.reserveParNom">
            <h2>🎯 Informations de Réservation</h2>
            <div class="detail-items">
              <div class="detail-item">
                <span class="label">Réservé par:</span>
                <span class="value">{{ don.reserveParNom }}</span>
              </div>
              <div class="detail-item" *ngIf="don.dateReservation">
                <span class="label">Date de Réservation:</span>
                <span class="value">{{ don.dateReservation | date:'medium' }}</span>
              </div>
            </div>
          </div>

          <!-- Dates -->
          <div class="detail-section">
            <h2>📅 Dates</h2>
            <div class="detail-items">
              <div class="detail-item">
                <span class="label">Créé le:</span>
                <span class="value">{{ don.dateCreation | date:'medium' }}</span>
              </div>
              <div class="detail-item" *ngIf="don.dateExpiration">
                <span class="label">Expires le:</span>
                <span class="value">{{ don.dateExpiration | date:'medium' }}</span>
              </div>
            </div>
          </div>
        </div>

        <!-- Actions -->
        <div class="actions">
          <a [routerLink]="['/dons', don.id, 'edit']" class="btn btn-warning">✏️ Modifier</a>
          <button class="btn btn-danger" (click)="confirmDelete()">🗑️ Supprimer</button>
        </div>
      </div>
    </div>
  `,
  styles: [`
    .detail-container {
      max-width: 900px;
      margin: 0 auto;
    }

    .header {
      margin-bottom: 20px;
    }

    .loading,
    .error-message {
      text-align: center;
      padding: 40px;
      background: #f8f9fa;
      border-radius: 8px;
      color: #7f8c8d;
    }

    .error-message {
      background-color: #ffe0e0;
      color: #c0392b;
      border: 1px solid #c0392b;
    }

    .detail-content {
      background: white;
      border-radius: 8px;
      box-shadow: 0 2px 10px rgba(0, 0, 0, 0.1);
      overflow: hidden;
    }

    .don-header {
      background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
      color: white;
      padding: 30px;
    }

    .header-title {
      display: flex;
      align-items: center;
      gap: 15px;
      margin-bottom: 15px;
    }

    .header-title h1 {
      margin: 0;
      font-size: 32px;
    }

    .badge {
      padding: 8px 15px;
      border-radius: 20px;
      font-size: 14px;
      font-weight: 600;
      white-space: nowrap;
    }

    .badge-disponible {
      background-color: rgba(255, 255, 255, 0.3);
      color: white;
    }

    .badge-reserve {
      background-color: rgba(243, 156, 18, 0.9);
      color: white;
    }

    .badge-livre {
      background-color: rgba(52, 152, 219, 0.9);
      color: white;
    }

    .badge-annule {
      background-color: rgba(231, 76, 60, 0.9);
      color: white;
    }

    .description {
      margin: 15px 0 0 0;
      font-size: 16px;
      line-height: 1.6;
      opacity: 0.95;
    }

    .details-grid {
      padding: 30px;
      display: grid;
      gap: 25px;
    }

    .detail-section {
      border-bottom: 1px solid #e0e0e0;
      padding-bottom: 20px;
    }

    .detail-section:last-child {
      border-bottom: none;
      padding-bottom: 0;
    }

    .detail-section h2 {
      margin: 0 0 15px 0;
      color: #2c3e50;
      font-size: 18px;
    }

    .detail-items {
      display: flex;
      flex-direction: column;
      gap: 12px;
    }

    .detail-item {
      display: flex;
      justify-content: space-between;
      padding: 10px 0;
    }

    .detail-item .label {
      font-weight: 600;
      color: #2c3e50;
      min-width: 150px;
    }

    .detail-item .value {
      color: #7f8c8d;
      text-align: right;
      flex: 1;
    }

    .detail-item a {
      color: #667eea;
      text-decoration: none;
    }

    .detail-item a:hover {
      text-decoration: underline;
    }

    .actions {
      padding: 20px 30px;
      background-color: #f8f9fa;
      display: flex;
      gap: 15px;
      justify-content: flex-end;
      flex-wrap: wrap;
    }

    .btn {
      padding: 12px 25px;
      border-radius: 4px;
      text-decoration: none;
      font-size: 14px;
      font-weight: 600;
      border: none;
      cursor: pointer;
      transition: background-color 0.3s ease;
    }

    .btn-secondary {
      background-color: #95a5a6;
      color: white;
    }

    .btn-secondary:hover {
      background-color: #7f8c8d;
    }

    .btn-warning {
      background-color: #f39c12;
      color: white;
    }

    .btn-warning:hover {
      background-color: #d68910;
    }

    .btn-danger {
      background-color: #e74c3c;
      color: white;
    }

    .btn-danger:hover {
      background-color: #c0392b;
    }

    @media (max-width: 768px) {
      .header-title {
        flex-direction: column;
        align-items: flex-start;
      }

      .header-title h1 {
        font-size: 24px;
      }

      .detail-item {
        flex-direction: column;
        gap: 5px;
      }

      .detail-item .label,
      .detail-item .value {
        text-align: left;
      }

      .actions {
        flex-direction: column;
      }

      .btn {
        width: 100%;
      }
    }
  `]
})
export class DonsDetailComponent implements OnInit {
  don: Don | null = null;
  loading = false;
  error: string | null = null;
  donId: number | null = null;

  constructor(
    private donsService: DonsService,
    private route: ActivatedRoute,
    private router: Router
  ) {}

  ngOnInit(): void {
    this.route.params.subscribe(params => {
      if (params['id']) {
        this.donId = params['id'];
        this.loadDon();
      }
    });
  }

  loadDon(): void {
    if (!this.donId) return;

    this.loading = true;
    this.error = null;

    this.donsService.getDonById(this.donId).subscribe({
      next: (data) => {
        this.don = data;
        this.loading = false;
      },
      error: (err) => {
        this.error = 'Erreur lors du chargement du don';
        console.error('Load Error:', err);
        this.loading = false;
      }
    });
  }

  confirmDelete(): void {
    if (!this.donId) return;
    if (confirm('Êtes-vous sûr de vouloir supprimer ce don ?')) {
      this.deleteDon();
    }
  }

  deleteDon(): void {
    if (!this.donId) return;

    this.donsService.deleteDon(this.donId).subscribe({
      next: () => {
        alert('Don supprimé avec succès');
        this.router.navigate(['/dons']);
      },
      error: (err) => {
        alert('Erreur lors de la suppression du don');
        console.error('Delete Error:', err);
      }
    });
  }

  goBack(): void {
    this.router.navigate(['/dons']);
  }
}
