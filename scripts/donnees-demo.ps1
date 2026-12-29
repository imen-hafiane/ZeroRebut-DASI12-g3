# Remplit l'application avec des articles, des offres, un don et un créneau pour la démonstration.
# Prérequis : docker compose up -d, tous les services healthy.
# Usage : powershell -ExecutionPolicy Bypass -File scripts\donnees-demo.ps1
param([string]$Gateway = 'http://localhost:8090', [string]$Keycloak = 'http://localhost:8180')
$ErrorActionPreference = 'Stop'
$ProgressPreference = 'SilentlyContinue'

$connexion = Invoke-RestMethod -Method Post -Uri "$Keycloak/realms/foodsave/protocol/openid-connect/token" -Body @{
    grant_type = 'password'; client_id = 'zerorebut-frontend'; username = 'commercant'; password = 'commercant'
}
$entetes = @{ Authorization = "Bearer $($connexion.access_token)"; Accept = 'application/json' }
$commercant = '00000000-0000-4000-8000-000000000002'

function Envoyer([string]$methode, [string]$chemin, $corps) {
    $p = @{ Method = $methode; Uri = "$Gateway$chemin"; Headers = $entetes }
    if ($null -ne $corps) {
        $p.Body = [Text.Encoding]::UTF8.GetBytes((ConvertTo-Json $corps -Depth 6)); $p.ContentType = 'application/json; charset=utf-8'
    }
    Invoke-RestMethod @p
}

$existantes = @((Envoyer GET "/api/offres?commercant=$commercant&size=100").content | ForEach-Object { $_.titre })
if ($existantes -contains 'Panier du boulanger') { Write-Host 'Les données de démo sont déjà là.'; exit 0 }

function Article($nom, $categorie, $quantite, $jours, $prix) {
    (Envoyer POST '/api/v1/stocks' @{
        nom = $nom; categorie = $categorie; unite = 'PIECE'; quantiteDisponible = $quantite; quantiteAlerte = 5; prixOriginal = $prix
        datePeremption = (Get-Date).AddDays($jours).ToString('yyyy-MM-dd'); idCommercant = $commercant; nomMagasin = 'Le Fournil de Carthage'
    }).id
}
$croissant = Article 'Croissant au beurre' 'BOULANGERIE_PATISSERIE' 60 1 1.2
$pain = Article 'Pain complet' 'BOULANGERIE_PATISSERIE' 40 2 0.9
$quiche = Article 'Quiche aux épinards' 'PLATS_PREPARES' 24 2 4.5
$tomate = Article 'Barquette de tomates' 'FRUITS_ET_LEGUMES' 30 3 2.8
$yaourt = Article 'Yaourt nature' 'PRODUITS_LAITIERS' 48 12 0.7

$connues = @{}
foreach ($c in (Envoyer GET '/api/categories')) { $connues[$c.nom] = $c.idCategorie }
function Categorie($nom) {
    if (-not $connues.ContainsKey($nom)) { $connues[$nom] = (Envoyer POST '/api/categories' @{ nom = $nom }).idCategorie }
    $connues[$nom]
}
function Offre($titre, $description, $categorie, $initial, $reduit, $paniers, $heures, $lignes) {
    $o = Envoyer POST '/api/offres' @{
        idCommercant = $commercant; titre = $titre; description = $description; prixInitial = $initial; prixReduit = $reduit
        dateExpiration = (Get-Date).AddHours($heures).ToString('yyyy-MM-ddTHH:mm:ss')
        panier = @{ nom = $titre; quantite = $paniers; idCategorie = (Categorie $categorie); lignes = @($lignes) }
    }
    [void](Envoyer PUT "/api/offres/$($o.idOffre)/publier")
}
Offre 'Panier du boulanger' 'Croissants et pain complet de la fournée du matin.' 'Boulangerie' 6.9 2.9 6 20 @(@{ idProduit = $croissant; quantite = 4 }, @{ idProduit = $pain; quantite = 1 })
Offre 'Déjeuner à emporter' 'Deux parts de quiche et une barquette de tomates.' 'Plats préparés' 11.8 5.5 4 26 @(@{ idProduit = $quiche; quantite = 2 }, @{ idProduit = $tomate; quantite = 1 })
Offre 'Goûter de famille' 'Six croissants et quatre yaourts.' 'Boulangerie' 10 4.2 3 44 @(@{ idProduit = $croissant; quantite = 6 }, @{ idProduit = $yaourt; quantite = 4 })

[void](Envoyer POST '/api/dons' @{
    titre = 'Pain complet'; description = 'Pains entiers, à consommer sous deux jours.'; quantite = 15; unite = 'PIECE'; donateurId = $commercant
    donateurNom = 'Le Fournil de Carthage'; adresseCollecte = '12 rue de Carthage, Tunis'; idArticleStock = $pain
    dateExpiration = (Get-Date).AddDays(2).ToString('yyyy-MM-ddTHH:mm:ss')
})
[void](Envoyer POST '/api/creneaux' @{
    dateDebut = (Get-Date).ToUniversalTime().ToString('yyyy-MM-ddTHH:mm:ssZ')
    dateFin = (Get-Date).ToUniversalTime().AddHours(20).ToString('yyyy-MM-ddTHH:mm:ssZ'); capaciteMax = 20
})
Write-Host 'Données de démo créées : 5 articles, 3 offres, 1 don, 1 créneau. Ouvre http://localhost:4200' -ForegroundColor Green
