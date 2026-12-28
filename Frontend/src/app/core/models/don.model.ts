export interface Don {
  id?: number;
  titre: string;
  description: string;
  typeDon: string;
  statut: string;
  quantite: number;
  unite: string;
  donateurId?: number;
  donateurNom: string;
  adresseCollecte?: string;
  dateCreation?: string;
  dateExpiration?: string;
  dateReservation?: string;
  reserveParId?: number;
  reserveParNom?: string;
}

export interface TypeDon {
  id?: number;
  nom: string;
}

export interface StatutDon {
  id?: number;
  nom: string;
}

export interface Personne {
  id?: number;
  nom: string;
  email: string;
  telephone?: string;
  adresse?: string;
}

export const TYPES_DON = [
  { id: 1, nom: 'ALIMENTAIRE' },
  { id: 2, nom: 'NON_ALIMENTAIRE' },
  { id: 3, nom: 'MEDICAL' },
  { id: 4, nom: 'VESTIMENTAIRE' }
];

export const STATUTS_DON = [
  { id: 1, nom: 'DISPONIBLE' },
  { id: 2, nom: 'RESERVE' },
  { id: 3, nom: 'COLLECTE' },
  { id: 4, nom: 'DISTRIBUE' },
  { id: 5, nom: 'ANNULE' }
];
