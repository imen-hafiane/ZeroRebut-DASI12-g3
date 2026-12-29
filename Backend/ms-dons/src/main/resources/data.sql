-- Données de test pour ms-dons (syntaxe H2) : chargées par les tests seulement, pas sur MySQL

INSERT INTO dons (titre, description, quantite, unite, type_don, statut, donateur_id, donateur_nom, adresse_collecte, date_creation, date_expiration)
VALUES 
('Pain frais', '10 baguettes du jour', 10, 'unités', 'ALIMENTAIRE', 'DISPONIBLE', '1', 'Boulangerie Martin', '12 rue de Paris, 75001 Paris', NOW(), DATEADD('DAY', 1, NOW())),
('Fruits et légumes', 'Tomates, carottes, pommes - surplus du marché', 25, 'kg', 'ALIMENTAIRE', 'DISPONIBLE', '2', 'Marché Bio de Lyon', '5 place Bellecour, 69002 Lyon', NOW(), DATEADD('DAY', 2, NOW())),
('Produits laitiers', 'Yaourts et fromages', 15, 'unités', 'ALIMENTAIRE', 'DISPONIBLE', '3', 'Fromagerie Dupont', '8 avenue Victor Hugo, 69003 Lyon', NOW(), DATEADD('DAY', 3, NOW())),
('Vêtements hiver', 'Manteaux, pulls, écharpes - bon état', 30, 'pièces', 'NON_ALIMENTAIRE', 'DISPONIBLE', '4', 'Association Emmaüs', '20 rue de la République, 75010 Paris', NOW(), NULL),
('Conserves', 'Boîtes de légumes, soupes, plats préparés', 50, 'boîtes', 'ALIMENTAIRE', 'RESERVE', '5', 'Supermarché Carrefour', '15 boulevard Haussmann, 75008 Paris', NOW(), DATEADD('DAY', 180, NOW()));

-- Mettre à jour la dernière ligne pour simuler une réservation
UPDATE dons 
SET reserve_par_id = '10', 
    reserve_par_nom = 'Les Restos du Cœur', 
    date_reservation = NOW()
WHERE titre = 'Conserves';
