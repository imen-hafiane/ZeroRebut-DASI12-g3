/** Date au format attendu par <input type="datetime-local">, à l'heure locale. */
export function pourChamp(date: Date): string {
  const d = new Date(date.getTime() - date.getTimezoneOffset() * 60_000);
  return d.toISOString().slice(0, 16);
}

export const dansJours = (jours: number): Date => new Date(Date.now() + jours * 86_400_000);
export const dansHeures = (heures: number): Date => new Date(Date.now() + heures * 3_600_000);

/** « ce soir à 19:30 », « demain à 10:00 », « le 4 janvier à 10:00 » */
export function echeance(valeur: string): string {
  const date = new Date(valeur);
  const heure = date.toLocaleTimeString('fr-FR', { hour: '2-digit', minute: '2-digit' });
  const jour = (d: Date) => new Date(d.getFullYear(), d.getMonth(), d.getDate()).getTime();
  const ecart = Math.round((jour(date) - jour(new Date())) / 86_400_000);
  if (ecart === 0) return `${date.getHours() >= 18 ? 'ce soir' : "aujourd'hui"} à ${heure}`;
  if (ecart === 1) return `demain à ${heure}`;
  return `le ${date.toLocaleDateString('fr-FR', { day: 'numeric', month: 'long' })} à ${heure}`;
}
