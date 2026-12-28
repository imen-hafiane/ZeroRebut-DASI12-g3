import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterModule } from '@angular/router';
import { FormsModule } from '@angular/forms';
import { DonsService } from '../../../../core/services/dons.service';
import { Don, TYPES_DON, STATUTS_DON } from '../../../../core/models/don.model';

@Component({
  selector: 'app-dons-list',
  standalone: true,
  imports: [CommonModule, RouterModule, FormsModule],
  template: `
    <div class="dons-list-container">
      <div class="header">
        <h1>📋 Liste des Dons</h1>
        <a routerLink="/dons/new" class="btn btn-primary">➕ Créer un Don</a>
      </div>

      <!-- Filters Section -->
      <div class="filters-section">
        <h3>🔍 Filtrer les Dons</h3>
        <div class="filters-grid">
          <div class="filter-group">
            <label for="typeFilter">Type de Don:</label>
            <select id="typeFilter" [(ngModel)]="selectedType" (change)="applyFilters()">
              <option value="">Tous les types</option>
              <option *ngFor="let type of TYPES_DON" [value]="type.nom">
                {{ type.nom }}
              </option>
            </select>
          </div>

          <div class="filter-group">
            <label for="statutFilter">Statut:</label>
            <select id="statutFilter" [(ngModel)]="selectedStatut" (change)="applyFilters()">
              <option value="">Tous les statuts</option>
              <option *ngFor="let statut of STATUTS_DON" [value]="statut.nom">
                {{ statut.nom }}
              </option>
            </select>
          </div>

          <div class="filter-group">
            <label for="donationSearch">Rechercher:</label>
            <input 
              type="text" 
              id="donationSearch" 
              [(ngModel)]="searchTerm" 
              placeholder="Libellé, description..."
              (keyup)="applyFilters()"
            />
          </div>

          <button class="btn btn-secondary" (click)="resetFilters()">🔄 Réinitialiser</button>
        </div>
      </div>

      <!-- Loading State -->
      <div *ngIf="loading" class="loading">
        <p>⏳ Chargement des dons...</p>
      </div>

      <!-- Error State -->
      <div *ngIf="error" class="error-message">
        <p>❌ {{ error }}</p>
        <button class="btn btn-secondary" (click)="loadDons()">Réessayer</button>
      </div>

      <!-- No Results State -->
      <div *ngIf="!loading && !error && filteredDons.length === 0" class="no-results">
        <p>😕 Aucun don trouvé</p>
      </div>

      <!-- Dons Table -->
      <div *ngIf="!loading && !error && filteredDons.length > 0" class="dons-grid">
        <div *ngFor="let don of filteredDons" class="don-card">
          <div class="don-header">
            <h3>{{ don.titre }}</h3>
            <span class="badge" [ngClass]="'badge-' + don.statut.toLowerCase()">
              {{ don.statut }}
            </span>
          </div>

          <div class="don-body">
            <p class="description">{{ don.description }}</p>
            
            <div class="don-info">
              <div class="info-row">
                <span class="label">Type:</span>
                <span class="value">{{ don.typeDon }}</span>
              </div>
              <div class="info-row">
                <span class="label">Quantité:</span>
                <span class="value">{{ don.quantite }} {{ don.unite }}</span>
              </div>
              <div class="info-row">
                <span class="label">Donateur:</span>
                <span class="value">{{ don.donateurNom }}</span>
              </div>
              <div class="info-row" *ngIf="don.reserveParNom">
                <span class="label">Réservé par:</span>
                <span class="value">{{ don.reserveParNom }}</span>
              </div>
              <div class="info-row">
                <span class="label">Créé:</span>
                <span class="value">{{ don.dateCreation | date:'short' }}</span>
              </div>
            </div>
          </div>

          <div class="don-footer">
            <a [routerLink]="['/dons', don.id]" class="btn btn-small btn-info">👁️ Voir</a>
            <a [routerLink]="['/dons', don.id, 'edit']" class="btn btn-small btn-warning">✏️ Modifier</a>
            <button class="btn btn-small btn-danger" (click)="confirmDelete(don.id)">🗑️ Supprimer</button>
          </div>
        </div>
      </div>

      <!-- Summary -->
      <div *ngIf="!loading && !error && filteredDons.length > 0" class="summary">
        <p>Affichage de {{ filteredDons.length }} don(s) sur {{ allDons.length }}</p>
      </div>
    </div>
  `,
  styles: [`
    .dons-list-container {
      max-width: 1200px;
      margin: 0 auto;
    }

    .header {
      display: flex;
      justify-content: space-between;
      align-items: center;
      margin-bottom: 30px;
      padding-bottom: 20px;
      border-bottom: 2px solid #e0e0e0;
    }

    .header h1 {
      margin: 0;
      color: #2c3e50;
    }

    .filters-section {
      background: #f8f9fa;
      padding: 25px;
      border-radius: 8px;
      margin-bottom: 30px;
    }

    .filters-section h3 {
      margin-top: 0;
      color: #2c3e50;
    }

    .filters-grid {
      display: grid;
      grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
      gap: 15px;
      align-items: flex-end;
    }

    .filter-group {
      display: flex;
      flex-direction: column;
    }

    .filter-group label {
      font-weight: 600;
      margin-bottom: 5px;
      color: #2c3e50;
    }

    .filter-group select,
    .filter-group input {
      padding: 10px;
      border: 1px solid #bdc3c7;
      border-radius: 4px;
      font-size: 14px;
    }

    .dons-grid {
      display: grid;
      grid-template-columns: repeat(auto-fill, minmax(350px, 1fr));
      gap: 20px;
      margin-bottom: 30px;
    }

    .don-card {
      background: white;
      border: 1px solid #e0e0e0;
      border-radius: 8px;
      overflow: hidden;
      box-shadow: 0 2px 5px rgba(0, 0, 0, 0.1);
      transition: box-shadow 0.3s ease;
    }

    .don-card:hover {
      box-shadow: 0 5px 15px rgba(0, 0, 0, 0.2);
    }

    .don-header {
      background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
      color: white;
      padding: 15px;
      display: flex;
      justify-content: space-between;
      align-items: center;
    }

    .don-header h3 {
      margin: 0;
      font-size: 18px;
    }

    .badge {
      padding: 5px 10px;
      border-radius: 20px;
      font-size: 12px;
      font-weight: 600;
      white-space: nowrap;
    }

    .badge-disponible {
      background-color: #27ae60;
    }

    .badge-reserve {
      background-color: #f39c12;
    }

    .badge-livre {
      background-color: #3498db;
    }

    .badge-annule {
      background-color: #e74c3c;
    }

    .don-body {
      padding: 15px;
      border-bottom: 1px solid #e0e0e0;
    }

    .description {
      color: #7f8c8d;
      margin: 0 0 15px 0;
      font-size: 14px;
      line-height: 1.5;
    }

    .don-info {
      display: flex;
      flex-direction: column;
      gap: 8px;
    }

    .info-row {
      display: flex;
      justify-content: space-between;
      font-size: 13px;
    }

    .info-row .label {
      font-weight: 600;
      color: #2c3e50;
    }

    .info-row .value {
      color: #7f8c8d;
      text-align: right;
    }

    .don-footer {
      padding: 15px;
      display: flex;
      gap: 10px;
      flex-wrap: wrap;
      justify-content: space-between;
    }

    .btn {
      padding: 8px 15px;
      border-radius: 4px;
      text-decoration: none;
      font-size: 13px;
      font-weight: 600;
      border: none;
      cursor: pointer;
      transition: background-color 0.3s ease;
    }

    .btn-primary {
      background-color: #667eea;
      color: white;
    }

    .btn-primary:hover {
      background-color: #764ba2;
    }

    .btn-secondary {
      background-color: #95a5a6;
      color: white;
    }

    .btn-secondary:hover {
      background-color: #7f8c8d;
    }

    .btn-small {
      padding: 6px 12px;
      font-size: 12px;
      flex: 1;
    }

    .btn-info {
      background-color: #3498db;
      color: white;
    }

    .btn-info:hover {
      background-color: #2980b9;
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

    .loading,
    .error-message,
    .no-results {
      text-align: center;
      padding: 40px;
      color: #7f8c8d;
      font-size: 16px;
    }

    .error-message {
      background-color: #ffe0e0;
      border-radius: 8px;
      color: #c0392b;
    }

    .summary {
      text-align: center;
      color: #7f8c8d;
      font-size: 14px;
    }

    @media (max-width: 768px) {
      .header {
        flex-direction: column;
        gap: 15px;
      }

      .dons-grid {
        grid-template-columns: 1fr;
      }

      .filters-grid {
        grid-template-columns: 1fr;
      }

      .don-footer {
        flex-direction: column;
      }

      .btn-small {
        width: 100%;
      }
    }
  `]
})
export class DonsListComponent implements OnInit {
  dons: Don[] = [];
  allDons: Don[] = [];
  filteredDons: Don[] = [];
  loading = false;
  error: string | null = null;
  
  selectedType = '';
  selectedStatut = '';
  searchTerm = '';

  TYPES_DON = TYPES_DON;
  STATUTS_DON = STATUTS_DON;

  constructor(private donsService: DonsService) {}

  ngOnInit(): void {
    this.loadDons();
  }

  loadDons(): void {
    this.loading = true;
    this.error = null;
    
    console.log('📋 DonsListComponent - Loading all dons...');
    
    this.donsService.getAllDons().subscribe({
      next: (data) => {
        console.log('✅ DonsListComponent - Data received:', data);
        console.log('✅ DonsListComponent - Data count:', data.length);
        this.allDons = data;
        this.filteredDons = data;
        this.loading = false;
        console.log('✅ DonsListComponent - filteredDons:', this.filteredDons);
      },
      error: (err) => {
        this.error = 'Erreur lors du chargement des dons. Vérifiez que l\'API Gateway et ms-dons sont en cours d\'exécution.';
        console.error('❌ DonsListComponent - API Error:', err);
        this.loading = false;
      }
    });
  }

  applyFilters(): void {
    this.filteredDons = this.allDons.filter(don => {
      const typeMatch = !this.selectedType || don.typeDon === this.selectedType;
      const statutMatch = !this.selectedStatut || don.statut === this.selectedStatut;
      const searchMatch = !this.searchTerm || 
        don.titre.toLowerCase().includes(this.searchTerm.toLowerCase()) ||
        don.description.toLowerCase().includes(this.searchTerm.toLowerCase());
      
      return typeMatch && statutMatch && searchMatch;
    });
  }

  resetFilters(): void {
    this.selectedType = '';
    this.selectedStatut = '';
    this.searchTerm = '';
    this.filteredDons = [...this.allDons];
  }

  confirmDelete(id: number | undefined): void {
    if (!id) return;
    if (confirm('Êtes-vous sûr de vouloir supprimer ce don ?')) {
      this.deleteDon(id);
    }
  }

  deleteDon(id: number): void {
    this.donsService.deleteDon(id).subscribe({
      next: () => {
        this.allDons = this.allDons.filter(d => d.id !== id);
        this.applyFilters();
        alert('Don supprimé avec succès');
      },
      error: (err) => {
        alert('Erreur lors de la suppression du don');
        console.error('Delete Error:', err);
      }
    });
  }
}
