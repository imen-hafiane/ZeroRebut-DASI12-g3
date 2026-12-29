-- Script d'initialisation MySQL pour ms-dons
-- À exécuter en tant qu'administrateur MySQL

-- 1. Créer la base de données
CREATE DATABASE IF NOT EXISTS zerorebut_dons 
    CHARACTER SET utf8mb4 
    COLLATE utf8mb4_unicode_ci;

-- 2. Créer un utilisateur dédié (recommandé pour la production)
CREATE USER IF NOT EXISTS 'zerorebut_user'@'localhost' IDENTIFIED BY 'ZeroRebut2024!';

-- 3. Donner les privilèges
GRANT ALL PRIVILEGES ON zerorebut_dons.* TO 'zerorebut_user'@'localhost';
FLUSH PRIVILEGES;

-- 4. Vérifier
SHOW DATABASES LIKE 'zerorebut_dons';
SELECT User, Host FROM mysql.user WHERE User = 'zerorebut_user';

-- 5. Se connecter à la base (optionnel)
USE zerorebut_dons;

-- La table 'dons' sera créée automatiquement par Hibernate au premier démarrage
-- Les données de test seront insérées automatiquement via data.sql

-- Pour tester la connexion manuellement après création :
-- mysql -u zerorebut_user -p zerorebut_dons
-- (entrer le mot de passe : ZeroRebut2024!)
