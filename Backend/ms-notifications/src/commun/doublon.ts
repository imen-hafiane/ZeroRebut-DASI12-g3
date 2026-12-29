/** Deux livraisons simultanées du même message : l'index unique refuse la seconde, il n'y a rien à refaire. */
export function ignorerDoublon(erreur: { code?: number }): void {
  if (erreur.code !== 11000) {
    throw erreur;
  }
}
