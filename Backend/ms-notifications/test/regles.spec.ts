import { notificationsPour } from '../src/evenements/regles';

describe('notificationsPour', () => {
  it('prévient le client et le commerçant', () => {
    const n = notificationsPour('ReservationConfirmee', { idReservation: 7, idBeneficiaire: 'client-1', idCommercant: 'com-1' });
    expect(n.map((x) => x.destinataire)).toEqual(['client-1', 'com-1']);
    expect(n[0].message).toContain('n° 7');
  });

  it('ignore un destinataire absent', () => {
    expect(notificationsPour('ReservationAnnulee', { idReservation: 7 })).toEqual([]);
  });

  it("ne notifie personne pour un événement sans règle", () => {
    expect(notificationsPour('offre.publiee', { idCommercant: 'com-1' })).toEqual([]);
    expect(notificationsPour('constructor', { idCommercant: 'com-1' })).toEqual([]);
  });

  it('distingue une réservation et un don pour la collecte', () => {
    const base = { idBeneficiaire: 'b', idCommercant: 'c' };
    expect(notificationsPour('CollectePlanifiee', { ...base, idReservation: 1 })[0].message).toContain('réservation n° 1');
    expect(notificationsPour('CollectePlanifiee', { ...base, idAttributionDon: 2 })[0].message).toContain('don n° 2');
  });
});
