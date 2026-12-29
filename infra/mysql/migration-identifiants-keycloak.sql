-- À exécuter sur les bases créées avant cette version (inutile sur une base neuve ; peut être relancé sans risque).
-- ddl-auto=update ajoute les colonnes manquantes mais ne garantit pas le changement de type des existantes.

-- MS1 : identifiant Keycloak + nouveau statut BLOQUE (refusé si la colonne est un ENUM MySQL)
ALTER TABLE db_stocks.articles_stock
    MODIFY id_commercant VARCHAR(64) NOT NULL,
    MODIFY statut VARCHAR(30) NOT NULL;

-- MS5
ALTER TABLE db_collectes.collecte
    MODIFY id_beneficiaire VARCHAR(64),
    MODIFY id_commercant VARCHAR(64);
ALTER TABLE db_collectes.confirmation_remise
    MODIFY id_agent VARCHAR(64);

-- MS3 : montants au millime près
ALTER TABLE db_reservations.commande MODIFY montant_total DECIMAL(13,3);
ALTER TABLE db_reservations.paiement MODIFY montant DECIMAL(13,3);
