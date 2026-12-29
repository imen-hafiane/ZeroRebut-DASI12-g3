export type Donnees = Record<string, unknown>;

export interface NotificationACreer {
  destinataire: string;
  titre: string;
  message: string;
}

type Texte = (d: Donnees) => { titre: string; message: string };
interface Regle {
  /** Champ de l'événement qui contient l'utilisateur -> texte à lui envoyer. */
  [champDestinataire: string]: Texte;
}

const texte = (titre: string, message: (d: Donnees) => string): Texte => (d) => ({ titre, message: message(d) });

const objet = (d: Donnees): string =>
  d.idReservation ? `la réservation n° ${d.idReservation}` : `l'attribution de don n° ${d.idAttributionDon}`;

/** Clé = routing key RabbitMQ. Un événement absent d'ici est seulement tracé dans l'historique. */
const REGLES: Record<string, Regle> = {
  // MS3 · Réservations
  ReservationConfirmee: {
    idBeneficiaire: texte('Réservation confirmée', (d) =>
      `Votre réservation n° ${d.idReservation} est confirmée. Choisissez un créneau de collecte.`),
    idCommercant: texte('Nouvelle réservation', (d) => `La réservation n° ${d.idReservation} est confirmée.`),
  },
  ReservationAnnulee: {
    idBeneficiaire: texte('Réservation annulée', (d) => `Votre réservation n° ${d.idReservation} est annulée.`),
    idCommercant: texte('Réservation annulée', (d) =>
      `La réservation n° ${d.idReservation} est annulée : ses paniers sont remis en vente.`),
  },
  // MS4 · Dons
  DonAttribue: {
    idBeneficiaire: texte('Don attribué', (d) =>
      `Le don n° ${d.idDon} vous est attribué. Choisissez un créneau de collecte.`),
    idCommercant: texte('Don réservé', (d) => `Votre don n° ${d.idDon} a trouvé un bénéficiaire.`),
  },
  AttributionDonAnnulee: {
    idBeneficiaire: texte('Attribution annulée', (d) => `Le don n° ${d.idDon} ne vous est plus attribué.`),
    idCommercant: texte('Attribution annulée', (d) => `L'attribution de votre don n° ${d.idDon} est annulée.`),
  },
  // MS5 · Collecte
  CollectePlanifiee: {
    idBeneficiaire: texte('Collecte planifiée', (d) => `La collecte pour ${objet(d)} est planifiée.`),
    idCommercant: texte('Collecte planifiée', (d) => `Une collecte est planifiée pour ${objet(d)}.`),
  },
  RemiseConfirmee: {
    idBeneficiaire: texte('Collecte terminée', (d) => `Vous avez récupéré ${objet(d)}. Merci !`),
    idCommercant: texte('Remise confirmée', (d) => `La remise pour ${objet(d)} est confirmée.`),
  },
  CollecteNonRecuperee: {
    idBeneficiaire: texte('Collecte manquée', (d) => `Le créneau est dépassé pour ${objet(d)}.`),
    idCommercant: texte('Collecte non récupérée', (d) => `Personne n'est venu pour ${objet(d)}.`),
  },
  // MS2 · Offres
  'offre.suspendue': {
    idCommercant: texte('Offre suspendue', (d) => `Votre offre « ${d.titre} » est suspendue.`),
  },
  'offre.epuisee': {
    idCommercant: texte('Offre épuisée', (d) => `Tous les paniers de l'offre « ${d.titre} » sont réservés.`),
  },
  // MS6 · Signalements
  SignalementSoumis: {
    idUtilisateur: texte('Signalement reçu', (d) => `Votre signalement n° ${d.idSignalement} sera examiné.`),
  },
  SignalementTraite: {
    idUtilisateur: texte('Signalement traité', (d) =>
      `Votre signalement n° ${d.idSignalement} a été ${d.decision === 'ACCEPTE' ? 'accepté' : 'rejeté'}.`),
  },
};

export function notificationsPour(type: string, donnees: Donnees): NotificationACreer[] {
  return Object.entries(Object.hasOwn(REGLES, type) ? REGLES[type] : {}).flatMap(([champ, rediger]) => {
    const destinataire = donnees[champ];
    return typeof destinataire === 'string' && destinataire ? [{ destinataire, ...rediger(donnees) }] : [];
  });
}
