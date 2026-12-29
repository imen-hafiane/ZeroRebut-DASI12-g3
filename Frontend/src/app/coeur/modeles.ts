// Données échangées avec les microservices. Les noms sont ceux du backend.

export interface Page<T> { content: T[]; page: number; size: number; totalElements: number; totalPages: number }

// MS1 Stocks
export interface Article {
  id: number; nom: string; description?: string; categorie: string; unite: string;
  quantiteDisponible: number; quantiteAlerte: number; prixOriginal: number;
  datePeremption: string; statut: string; idCommercant: string; nomMagasin: string; rayonStockage?: string;
  joursRestantsAvantPeremption?: number; estEnAlerteQuantite?: boolean; estProchePeremption?: boolean;
}

// MS2 Offres
export interface Categorie { idCategorie: number; nom: string }
export interface LignePanier { idLigne: number; idProduit: number; quantite: number }
export interface Offre {
  idOffre: number; idCommercant: string; titre: string; description?: string;
  prixInitial: number; prixReduit: number; pourcentageReduction: number; quantiteDisponible: number;
  dateExpiration: string; statut: string;
  panier: { nom: string; quantite: number; categorie: Categorie; lignes: LignePanier[] };
}

// MS3 Réservations
export interface Reservation {
  idReservation: number; idClient: string; idCommercant: string; idOffre: number;
  quantite: number; prixUnitaire: number; dateReservation: string; statut: string;
  annulation?: { motif: string } | null;
}
export interface Commande {
  idCommande: number; idReservation: number; numeroCommande: string; dateCommande: string; montantTotal: number; statut: string;
}

// MS4 Dons
export interface Don {
  id: number; titre: string; description: string; quantite: number; unite: string; statut: string;
  donateurId: string; donateurNom?: string; adresseCollecte?: string; dateExpiration?: string;
  reserveParId?: string; reserveParNom?: string; idArticleStock?: number; idAttributionDon?: number;
}

// MS5 Collecte
export interface Creneau {
  idCreneau: number; idCommercant?: string; dateDebut: string; dateFin: string; capaciteMax: number; placesReservees: number;
}
export interface Collecte {
  idCollecte: number; type: 'COMMANDE' | 'DON'; idReservation?: number; idAttributionDon?: number;
  idCreneau?: number; idBeneficiaire: string; idCommercant: string; statut: string; dateDebut?: string; dateFin?: string;
}

// MS6 Signalements
export interface ActionCorrective { idAction: number; typeAction: string; idEntiteCible?: number; motif: string; statut: string }
export interface Traitement { idTraitement: number; decision: string; commentaire?: string; dateTraitement: string; actions: ActionCorrective[] }
export interface Signalement {
  idSignalement: number; idOffre?: number; idProduit?: number; idCollecte?: number; type: string; description?: string;
  dateSignalement: string; statut: string; priorite?: string; traitements?: Traitement[];
}

// MS7 Notifications
export interface PageNotifications<T> { contenu: T[]; page: number; taille: number; total: number }
export interface Notification { _id: string; type: string; titre: string; message: string; lue: boolean; dateCreation: string }
export interface Evenement { _id: string; type: string; donnees: Record<string, unknown>; dateReception: string }

/** Texte affiché pour chaque valeur technique du backend. */
const LIBELLES: Record<string, string> = {
  // statuts
  DISPONIBLE: 'Disponible', PROCHE_PEREMPTION: 'À écouler vite', RESERVE_OFFRE: 'Dans une offre', RESERVE_DON: 'Dans un don',
  VENDU: 'Vendu', DONNE: 'Donné', PERIME: 'Périmé', REBUTE: 'Jeté', BLOQUE: 'Bloqué',
  BROUILLON: 'Brouillon', SUSPENDUE: 'Suspendue', EPUISEE: 'Épuisée', EXPIREE: 'Expirée', ANNULEE: 'Annulée',
  EN_ATTENTE: 'En attente', CONFIRMEE: 'Confirmée', TERMINEE: 'Payée et remise',
  RESERVE: 'Réservé', COLLECTE: 'Récupéré', DISTRIBUE: 'Distribué', ANNULE: 'Annulé',
  A_PLANIFIER: 'À planifier', PLANIFIEE: 'Planifiée', EN_ATTENTE_RETRAIT: 'Prête à retirer', RECUPEREE: 'Récupérée', NON_RECUPEREE: 'Manquée',
  SOUMIS: 'À examiner', EN_COURS: 'En cours', RESOLU: 'Accepté', REJETE: 'Rejeté', EXECUTEE: 'Faite', ECHOUEE: 'Échouée', DEMANDEE: 'Demandée',
  // catégories et unités
  FRUITS_ET_LEGUMES: 'Fruits et légumes', BOULANGERIE_PATISSERIE: 'Boulangerie et pâtisserie', PRODUITS_LAITIERS: 'Produits laitiers',
  VIANDES_ET_POISSONS: 'Viandes et poissons', EPICERIE_SUCREE: 'Épicerie sucrée', EPICERIE_SALEE: 'Épicerie salée',
  PLATS_PREPARES: 'Plats préparés', SURGELES: 'Surgelés', BOISSONS: 'Boissons',
  PIECE: 'pièce', KG: 'kg', GRAMME: 'g', LITRE: 'litre', LOT: 'lot', PACK: 'pack',
  // signalements
  PRODUIT_PERIME: 'Produit périmé', PRODUIT_ABIME: 'Produit abîmé', PANIER_NON_CONFORME: 'Panier non conforme',
  FAIBLE: 'Faible', MOYENNE: 'Moyenne', ELEVEE: 'Élevée', CRITIQUE: 'Critique',
  SUSPENDRE_OFFRE: "Suspendre l'offre", BLOQUER_LOT: 'Bloquer le lot', AUCUNE_ACTION: 'Aucune action',
};

export const libelle = (valeur?: string | null): string => (valeur ? (LIBELLES[valeur] ?? valeur) : '');

/** « 1 pièce », « 12 pièces », « 3 kg » */
export function quantite(nombre: number, unite: string): string {
  const nom = libelle(unite);
  return `${nombre.toLocaleString('fr-FR')} ${nom}${nombre >= 2 && nom.length > 2 ? 's' : ''}`;
}

export const CATEGORIES_PRODUIT = [
  'FRUITS_ET_LEGUMES', 'BOULANGERIE_PATISSERIE', 'PRODUITS_LAITIERS', 'VIANDES_ET_POISSONS',
  'EPICERIE_SUCREE', 'EPICERIE_SALEE', 'PLATS_PREPARES', 'SURGELES', 'BOISSONS',
];
export const UNITES = ['PIECE', 'KG', 'GRAMME', 'LITRE', 'LOT', 'PACK'];
