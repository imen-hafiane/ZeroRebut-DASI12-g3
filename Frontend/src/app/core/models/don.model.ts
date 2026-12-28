export interface Don {
  id?: number;
  libelle: string;
  description: string;
  typeDon: TypeDon;
  statutDon: StatutDon;
  quantite: number;
  unite: string;
  donateur: Personne;
  beneficiaire?: Personne;
  dateCreation?: string;
  dateModification?: string;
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
  { id: 3, nom: 'LIVRE' },
  { id: 4, nom: 'ANNULE' }
];
