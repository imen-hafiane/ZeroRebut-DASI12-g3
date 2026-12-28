import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Don } from '../models/don.model';

@Injectable({
  providedIn: 'root'
})
export class DonsService {
  private apiUrl = '/api/dons'; // Will use gateway (http://localhost:8080/api/dons)

  constructor(private http: HttpClient) {}

  // Get all dons
  getAllDons(): Observable<Don[]> {
    return this.http.get<Don[]>(this.apiUrl);
  }

  // Get don by ID
  getDonById(id: number): Observable<Don> {
    return this.http.get<Don>(`${this.apiUrl}/${id}`);
  }

  // Get dons by status
  getDonsByStatus(statut: string): Observable<Don[]> {
    return this.http.get<Don[]>(`${this.apiUrl}/statut/${statut}`);
  }

  // Get dons by type
  getDonsByType(type: string): Observable<Don[]> {
    return this.http.get<Don[]>(`${this.apiUrl}/type/${type}`);
  }

  // Get dons by donor email
  getDonsByDonateur(email: string): Observable<Don[]> {
    return this.http.get<Don[]>(`${this.apiUrl}/donateur/${email}`);
  }

  // Get dons by beneficiary email
  getDonsByBeneficiaire(email: string): Observable<Don[]> {
    return this.http.get<Don[]>(`${this.apiUrl}/beneficiaire/${email}`);
  }

  // Create new don
  createDon(don: Don): Observable<Don> {
    return this.http.post<Don>(this.apiUrl, don);
  }

  // Update don
  updateDon(id: number, don: Don): Observable<Don> {
    return this.http.put<Don>(`${this.apiUrl}/${id}`, don);
  }

  // Delete don
  deleteDon(id: number): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/${id}`);
  }

  // Search dons with filters
  searchDons(filters: any): Observable<Don[]> {
    let params = new HttpParams();
    
    if (filters.statut) {
      return this.getDonsByStatus(filters.statut);
    }
    if (filters.type) {
      return this.getDonsByType(filters.type);
    }
    if (filters.donateur) {
      return this.getDonsByDonateur(filters.donateur);
    }
    if (filters.beneficiaire) {
      return this.getDonsByBeneficiaire(filters.beneficiaire);
    }
    
    return this.getAllDons();
  }
}
