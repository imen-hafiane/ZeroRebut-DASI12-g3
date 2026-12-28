import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ReactiveFormsModule, FormBuilder, FormGroup, Validators } from '@angular/forms';
import { ActivatedRoute, Router } from '@angular/router';
import { DonsService } from '../../../../core/services/dons.service';
import { Don, TYPES_DON, STATUTS_DON } from '../../../../core/models/don.model';

@Component({
  selector: 'app-dons-form',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule],
  template: `
    <div class="form-container">
      <div class="form-header">
        <h1>{{ isEditMode ? '✏️ Modifier le Don' : '➕ Créer un Nouveau Don' }}</h1>
      </div>

      <div *ngIf="error" class="error-message">
        <p>❌ {{ error }}</p>
      </div>

      <form [formGroup]="donForm" (ngSubmit)="onSubmit()" class="don-form">
        
        <!-- Libellé -->
        <div class="form-group">
          <label for="libelle">Libellé du Don *</label>
          <input 
            type="text" 
            id="libelle" 
            formControlName="libelle"
            placeholder="Ex: Pain frais, Vêtements"
            class="form-control"
          />
          <small *ngIf="isFieldInvalid('libelle')" class="error">
            Le libellé est requis
          </small>
        </div>

        <!-- Description -->
        <div class="form-group">
          <label for="description">Description *</label>
          <textarea 
            id="description" 
            formControlName="description"
            placeholder="Décrivez le don en détail..."
            rows="4"
            class="form-control"
          ></textarea>
          <small *ngIf="isFieldInvalid('description')" class="error">
            La description est requise
          </small>
        </div>

        <!-- Type de Don -->
        <div class="form-group">
          <label for="typeDon">Type de Don *</label>
          <select id="typeDon" formControlName="typeDon" class="form-control">
            <option value="">Sélectionnez un type</option>
            <option *ngFor="let type of TYPES_DON" [value]="type.nom">
              {{ type.nom }}
            </option>
          </select>
          <small *ngIf="isFieldInvalid('typeDon')" class="error">
            Le type de don est requis
          </small>
        </div>

        <!-- Statut du Don -->
        <div class="form-group">
          <label for="statutDon">Statut du Don *</label>
          <select id="statutDon" formControlName="statutDon" class="form-control">
            <option value="">Sélectionnez un statut</option>
            <option *ngFor="let statut of STATUTS_DON" [value]="statut.nom">
              {{ statut.nom }}
            </option>
          </select>
          <small *ngIf="isFieldInvalid('statutDon')" class="error">
            Le statut est requis
          </small>
        </div>

        <!-- Quantité et Unité -->
        <div class="form-row">
          <div class="form-group">
            <label for="quantite">Quantité *</label>
            <input 
              type="number" 
              id="quantite" 
              formControlName="quantite"
              min="1"
              placeholder="10"
              class="form-control"
            />
            <small *ngIf="isFieldInvalid('quantite')" class="error">
              La quantité est requise et doit être positive
            </small>
          </div>

          <div class="form-group">
            <label for="unite">Unité *</label>
            <input 
              type="text" 
              id="unite" 
              formControlName="unite"
              placeholder="kg, L, pièce, etc."
              class="form-control"
            />
            <small *ngIf="isFieldInvalid('unite')" class="error">
              L'unité est requise
            </small>
          </div>
        </div>

        <!-- Donateur Information -->
        <fieldset class="form-fieldset">
          <legend>Informations du Donateur *</legend>

          <div class="form-group">
            <label for="donateur-nom">Nom du Donateur *</label>
            <input 
              type="text" 
              id="donateur-nom" 
              formControlName="donateurNom"
              placeholder="Jean Dupont"
              class="form-control"
            />
            <small *ngIf="isFieldInvalid('donateurNom')" class="error">
              Le nom du donateur est requis
            </small>
          </div>

          <div class="form-group">
            <label for="donateur-email">Email du Donateur *</label>
            <input 
              type="email" 
              id="donateur-email" 
              formControlName="donateurEmail"
              placeholder="jean@example.com"
              class="form-control"
            />
            <small *ngIf="isFieldInvalid('donateurEmail')" class="error">
              L'email du donateur est requis
            </small>
          </div>

          <div class="form-group">
            <label for="donateur-phone">Téléphone du Donateur</label>
            <input 
              type="tel" 
              id="donateur-phone" 
              formControlName="donateurTelephone"
              placeholder="+33 6 12 34 56 78"
              class="form-control"
            />
          </div>

          <div class="form-group">
            <label for="donateur-adresse">Adresse du Donateur</label>
            <input 
              type="text" 
              id="donateur-adresse" 
              formControlName="donateurAdresse"
              placeholder="123 Rue de la Paix, Paris"
              class="form-control"
            />
          </div>
        </fieldset>

        <!-- Bénéficiaire Information (Optional) -->
        <fieldset class="form-fieldset">
          <legend>Informations du Bénéficiaire (Optionnel)</legend>

          <div class="form-group">
            <label for="beneficiaire-nom">Nom du Bénéficiaire</label>
            <input 
              type="text" 
              id="beneficiaire-nom" 
              formControlName="beneficiaireNom"
              placeholder="Marie Durand"
              class="form-control"
            />
          </div>

          <div class="form-group">
            <label for="beneficiaire-email">Email du Bénéficiaire</label>
            <input 
              type="email" 
              id="beneficiaire-email" 
              formControlName="beneficiaireEmail"
              placeholder="marie@example.com"
              class="form-control"
            />
          </div>

          <div class="form-group">
            <label for="beneficiaire-phone">Téléphone du Bénéficiaire</label>
            <input 
              type="tel" 
              id="beneficiaire-phone" 
              formControlName="beneficiaireTelephone"
              placeholder="+33 6 98 76 54 32"
              class="form-control"
            />
          </div>

          <div class="form-group">
            <label for="beneficiaire-adresse">Adresse du Bénéficiaire</label>
            <input 
              type="text" 
              id="beneficiaire-adresse" 
              formControlName="beneficiaireAdresse"
              placeholder="456 Avenue de la Liberté, Lyon"
              class="form-control"
            />
          </div>
        </fieldset>

        <!-- Form Actions -->
        <div class="form-actions">
          <button type="submit" class="btn btn-primary" [disabled]="!donForm.valid || submitting">
            {{ submitting ? '⏳ Enregistrement...' : (isEditMode ? '💾 Modifier' : '➕ Créer') }}
          </button>
          <button type="button" class="btn btn-secondary" (click)="goBack()">
            ❌ Annuler
          </button>
        </div>
      </form>
    </div>
  `,
  styles: [`
    .form-container {
      max-width: 700px;
      margin: 0 auto;
    }

    .form-header {
      margin-bottom: 30px;
      padding-bottom: 20px;
      border-bottom: 2px solid #e0e0e0;
    }

    .form-header h1 {
      margin: 0;
      color: #2c3e50;
    }

    .error-message {
      background-color: #ffe0e0;
      border: 1px solid #c0392b;
      color: #c0392b;
      padding: 15px;
      border-radius: 4px;
      margin-bottom: 20px;
    }

    .don-form {
      background: white;
      padding: 25px;
      border-radius: 8px;
      box-shadow: 0 2px 10px rgba(0, 0, 0, 0.1);
    }

    .form-group {
      margin-bottom: 20px;
      display: flex;
      flex-direction: column;
    }

    .form-row {
      display: grid;
      grid-template-columns: 1fr 1fr;
      gap: 15px;
    }

    .form-group label {
      font-weight: 600;
      margin-bottom: 8px;
      color: #2c3e50;
    }

    .form-control {
      padding: 12px;
      border: 1px solid #bdc3c7;
      border-radius: 4px;
      font-size: 14px;
      font-family: inherit;
      transition: border-color 0.3s ease;
    }

    .form-control:focus {
      outline: none;
      border-color: #667eea;
      box-shadow: 0 0 5px rgba(102, 126, 234, 0.3);
    }

    textarea.form-control {
      resize: vertical;
      min-height: 100px;
    }

    .form-fieldset {
      border: 1px solid #e0e0e0;
      border-radius: 4px;
      padding: 20px;
      margin-bottom: 20px;
    }

    .form-fieldset legend {
      font-weight: 600;
      color: #2c3e50;
      padding: 0 10px;
    }

    .error {
      color: #e74c3c;
      font-size: 12px;
      margin-top: 5px;
    }

    .form-actions {
      display: flex;
      gap: 15px;
      margin-top: 30px;
      padding-top: 20px;
      border-top: 1px solid #e0e0e0;
    }

    .btn {
      flex: 1;
      padding: 12px 20px;
      border-radius: 4px;
      font-size: 16px;
      font-weight: 600;
      border: none;
      cursor: pointer;
      transition: background-color 0.3s ease;
    }

    .btn-primary {
      background-color: #667eea;
      color: white;
    }

    .btn-primary:hover:not(:disabled) {
      background-color: #764ba2;
    }

    .btn-primary:disabled {
      background-color: #bdc3c7;
      cursor: not-allowed;
    }

    .btn-secondary {
      background-color: #95a5a6;
      color: white;
    }

    .btn-secondary:hover {
      background-color: #7f8c8d;
    }

    @media (max-width: 768px) {
      .form-row {
        grid-template-columns: 1fr;
      }

      .form-actions {
        flex-direction: column;
      }

      .btn {
        width: 100%;
      }
    }
  `]
})
export class DonsFormComponent implements OnInit {
  donForm: FormGroup;
  isEditMode = false;
  submitting = false;
  error: string | null = null;
  donId: number | null = null;

  TYPES_DON = TYPES_DON;
  STATUTS_DON = STATUTS_DON;

  constructor(
    private fb: FormBuilder,
    private donsService: DonsService,
    private route: ActivatedRoute,
    private router: Router
  ) {
    this.donForm = this.createForm();
  }

  ngOnInit(): void {
    // Check if we're in edit mode
    this.route.params.subscribe(params => {
      if (params['id']) {
        this.isEditMode = true;
        this.donId = params['id'];
        this.loadDon(this.donId);
      }
    });
  }

  createForm(): FormGroup {
    return this.fb.group({
      libelle: ['', [Validators.required]],
      description: ['', [Validators.required]],
      typeDon: ['', [Validators.required]],
      statutDon: ['', [Validators.required]],
      quantite: ['', [Validators.required, Validators.min(1)]],
      unite: ['', [Validators.required]],
      donateurNom: ['', [Validators.required]],
      donateurEmail: ['', [Validators.required, Validators.email]],
      donateurTelephone: [''],
      donateurAdresse: [''],
      beneficiaireNom: [''],
      beneficiaireEmail: ['', [Validators.email]],
      beneficiaireTelephone: [''],
      beneficiaireAdresse: ['']
    });
  }

  loadDon(id: number): void {
    this.donsService.getDonById(id).subscribe({
      next: (don) => {
        this.donForm.patchValue({
          libelle: don.libelle,
          description: don.description,
          typeDon: don.typeDon.nom,
          statutDon: don.statutDon.nom,
          quantite: don.quantite,
          unite: don.unite,
          donateurNom: don.donateur.nom,
          donateurEmail: don.donateur.email,
          donateurTelephone: don.donateur.telephone || '',
          donateurAdresse: don.donateur.adresse || '',
          beneficiaireNom: don.beneficiaire?.nom || '',
          beneficiaireEmail: don.beneficiaire?.email || '',
          beneficiaireTelephone: don.beneficiaire?.telephone || '',
          beneficiaireAdresse: don.beneficiaire?.adresse || ''
        });
      },
      error: (err) => {
        this.error = 'Erreur lors du chargement du don';
        console.error('Load Error:', err);
      }
    });
  }

  onSubmit(): void {
    if (!this.donForm.valid) return;

    this.submitting = true;
    this.error = null;

    const formValue = this.donForm.value;
    const don: Don = {
      libelle: formValue.libelle,
      description: formValue.description,
      typeDon: { nom: formValue.typeDon },
      statutDon: { nom: formValue.statutDon },
      quantite: formValue.quantite,
      unite: formValue.unite,
      donateur: {
        nom: formValue.donateurNom,
        email: formValue.donateurEmail,
        telephone: formValue.donateurTelephone,
        adresse: formValue.donateurAdresse
      },
      beneficiaire: formValue.beneficiaireEmail ? {
        nom: formValue.beneficiaireNom,
        email: formValue.beneficiaireEmail,
        telephone: formValue.beneficiaireTelephone,
        adresse: formValue.beneficiaireAdresse
      } : undefined
    };

    const request = this.isEditMode && this.donId
      ? this.donsService.updateDon(this.donId, don)
      : this.donsService.createDon(don);

    request.subscribe({
      next: (result) => {
        this.submitting = false;
        alert(this.isEditMode ? 'Don modifié avec succès' : 'Don créé avec succès');
        this.router.navigate(['/dons']);
      },
      error: (err) => {
        this.submitting = false;
        this.error = 'Erreur lors de l\'enregistrement du don. Vérifiez vos données.';
        console.error('Submit Error:', err);
      }
    });
  }

  isFieldInvalid(fieldName: string): boolean {
    const field = this.donForm.get(fieldName);
    return !!(field && field.invalid && (field.dirty || field.touched));
  }

  goBack(): void {
    this.router.navigate(['/dons']);
  }
}
