# Scenario complet a travers la gateway : Keycloak, roles, OpenFeign et RabbitMQ.
# Prerequis : scripts\demarrer.ps1 termine, ou docker compose up -d --build avec tous les services healthy.
# Usage : powershell -ExecutionPolicy Bypass -File scripts\scenario.ps1
param(
    [string]$Gateway = 'http://localhost:8090',
    [string]$Keycloak = 'http://localhost:8180',
    [string]$Eureka = 'http://localhost:8761'
)
$ProgressPreference = 'SilentlyContinue'
$script:echecs = 0

function Verifier([string]$nom, [bool]$ok, [string]$detail = '') {
    if ($ok) { Write-Host "  OK     $nom" -ForegroundColor Green }
    else { $script:echecs++; Write-Host "  ECHEC  $nom  $detail" -ForegroundColor Red }
}
function Arreter([string]$message) { Write-Host "`nARRET : $message" -ForegroundColor Red; exit 1 }

# Renvoie toujours { Statut, Corps }, meme pour une erreur HTTP
function Appeler([string]$methode, [string]$chemin, $jeton, $corps) {
    $p = @{ Method = $methode; Uri = "$Gateway$chemin"; UseBasicParsing = $true; Headers = @{ Accept = 'application/json' }; TimeoutSec = 30 }
    if ($jeton) { $p.Headers.Authorization = "Bearer $jeton" }
    if ($null -ne $corps) {
        $p.Body = [Text.Encoding]::UTF8.GetBytes((ConvertTo-Json $corps -Depth 6))
        $p.ContentType = 'application/json'
    }
    try {
        $r = Invoke-WebRequest @p
        $json = $null
        if ($r.Content) { $json = $r.Content | ConvertFrom-Json }
        return [pscustomobject]@{ Statut = [int]$r.StatusCode; Corps = $json; Texte = '' }
    } catch {
        $statut = 0
        if ($_.Exception.Response) { $statut = [int]$_.Exception.Response.StatusCode }
        return [pscustomobject]@{ Statut = $statut; Corps = $null; Texte = "HTTP $statut $($_.ErrorDetails.Message)" }
    }
}
function Connecter([string]$utilisateur) {
    try {
        $r = Invoke-RestMethod -Method Post -Uri "$Keycloak/realms/foodsave/protocol/openid-connect/token" -Body @{
            grant_type = 'password'; client_id = 'zerorebut-frontend'; username = $utilisateur; password = $utilisateur; scope = 'openid'
        }
    } catch { Arreter "connexion Keycloak impossible pour '$utilisateur' : $($_.Exception.Message) $($_.ErrorDetails.Message)" }
    $b = $r.access_token.Split('.')[1].Replace('-', '+').Replace('_', '/')
    while ($b.Length % 4) { $b += '=' }
    $contenu = [Text.Encoding]::UTF8.GetString([Convert]::FromBase64String($b)) | ConvertFrom-Json
    return [pscustomobject]@{ Jeton = $r.access_token; Id = $contenu.sub; Roles = @($contenu.realm_access.roles) }
}

Write-Host '1. Services inscrits dans Eureka'
$attendus = 'API-GATEWAY','MS-STOCKS','MS-OFFRES','MS-RESERVATIONS','MS-DONS','MS-COLLECTE','MS-SIGNALEMENTS','MS-NOTIFICATIONS'
$manquants = $attendus
for ($i = 0; $i -lt 30 -and $manquants; $i++) {
    try {
        $apps = Invoke-RestMethod "$Eureka/eureka/apps" -Headers @{ Accept = 'application/json' }
        $noms = @($apps.applications.application | ForEach-Object { $_.name })
        $manquants = @($attendus | Where-Object { $noms -notcontains $_ })
    } catch { }
    if ($manquants) { Start-Sleep -Seconds 4 }
}
if ($manquants) { Arreter "services absents d'Eureka : $($manquants -join ', ')" }
Verifier 'tous les services sont inscrits' $true
# La gateway et Feign relisent la liste d'Eureka toutes les 30 secondes
foreach ($route in 'offres', 'v1/stocks', 'reservations', 'dons', 'collectes', 'signalements', 'notifications') {
    for ($i = 0; $i -lt 25; $i++) {
        if ((Appeler GET "/api/$route").Statut -notin 0, 500, 502, 503, 504) { break }
        Start-Sleep -Seconds 4
    }
}

Write-Host '2. Keycloak'
# 'Started' dans Docker ne veut pas dire pret : Keycloak met jusqu'a une minute a demarrer
$pret = $false
for ($i = 0; $i -lt 45 -and -not $pret; $i++) {
    try { $pret = (Invoke-RestMethod "$Keycloak/realms/foodsave" -TimeoutSec 5).realm -eq 'foodsave' } catch { }
    if (-not $pret) { Start-Sleep -Seconds 4 }
}
if (-not $pret) { Arreter 'Keycloak ne repond pas. Voir : docker compose logs --tail 40 keycloak' }
$commercant = Connecter 'commercant'; $client = Connecter 'consommateur'; $association = Connecter 'association'; $admin = Connecter 'admin'
foreach ($u in @(@('commercant', $commercant, 'COMMERCANT'), @('consommateur', $client, 'CONSOMMATEUR'), @('association', $association, 'ASSOCIATION'))) {
    Verifier "$($u[0]) : identifiant et role dans le jeton" ([bool]$u[1].Id -and $u[1].Roles -contains $u[2]) "id=$($u[1].Id) roles=$($u[1].Roles -join ',')"
}
if ($script:echecs) { Arreter 'le jeton Keycloak est incomplet, la suite ne peut pas marcher' }

Write-Host '3. Roles sur la gateway'
$r = Appeler GET '/api/v1/stocks'
Verifier 'sans jeton : 401' ($r.Statut -eq 401) $r.Texte
$r = Appeler POST '/api/v1/stocks/1/liberer?quantite=1' $client.Jeton
Verifier 'un client ne touche pas au stock : 403' ($r.Statut -eq 403) $r.Texte

Write-Host '4. Offre : ms-offres -> ms-stocks (Feign)'
$suffixe = Get-Date -Format 'yyyyMMddHHmmss'
$article = Appeler POST '/api/v1/stocks' $commercant.Jeton @{
    nom = "Croissants $suffixe"; categorie = 'BOULANGERIE_PATISSERIE'; unite = 'PIECE'; quantiteDisponible = 10; quantiteAlerte = 1
    prixOriginal = 2.5; datePeremption = (Get-Date).AddDays(10).ToString('yyyy-MM-dd'); idCommercant = $commercant.Id; nomMagasin = 'Boulangerie test'
}
if ($article.Statut -ne 201) { Arreter "creation de l'article : $($article.Texte)" }
$idArticle = $article.Corps.id
function Stock { (Appeler GET "/api/v1/stocks/$idArticle" $commercant.Jeton).Corps.quantiteDisponible }
$categorie = Appeler POST '/api/categories' $commercant.Jeton @{ nom = "Test $suffixe" }
if ($categorie.Statut -ne 201) { Arreter "creation de la categorie : $($categorie.Texte)" }
$offre = Appeler POST '/api/offres' $commercant.Jeton @{
    idCommercant = $commercant.Id; titre = "Panier $suffixe"; prixInitial = 12; prixReduit = 4.5
    dateExpiration = (Get-Date).AddDays(2).ToString('yyyy-MM-ddTHH:mm:ss')
    panier = @{ nom = 'Panier'; quantite = 3; idCategorie = $categorie.Corps.idCategorie; lignes = @(@{ idProduit = $idArticle; quantite = 2 }) }
}
if ($offre.Statut -ne 201) { Arreter "creation de l'offre : $($offre.Texte)" }
$idOffre = $offre.Corps.idOffre
$r = Appeler PUT "/api/offres/$idOffre/publier" $commercant.Jeton
if ($r.Statut -ne 200) { Arreter "publication de l'offre : $($r.Texte)" }
$q = Stock
Verifier 'publier 3 paniers de 2 articles : stock 10 -> 4' ($q -eq 4) "stock = $q"
$r = Appeler PUT "/api/offres/$idOffre/suspendre" $client.Jeton
Verifier 'un client ne suspend pas une offre : 403' ($r.Statut -eq 403) $r.Texte

Write-Host '5. Reservation : ms-reservations -> ms-offres (Feign)'
function Paniers { (Appeler GET "/api/offres/$idOffre").Corps.quantiteDisponible }
$reservation = Appeler POST '/api/reservations' $client.Jeton @{ idOffre = $idOffre; quantite = 2 }
if ($reservation.Statut -ne 201) { Arreter "reservation : $($reservation.Texte)" }
$idReservation = $reservation.Corps.idReservation
$q = Paniers
Verifier 'reserver 2 paniers : offre 3 -> 1' ($q -eq 1) "paniers = $q"
$r = Appeler POST '/api/reservations' $client.Jeton @{ idOffre = $idOffre; quantite = 2 }
Verifier 'reserver plus que le reste : refuse (400)' ($r.Statut -eq 400) $r.Texte
$r = Appeler PUT "/api/reservations/$idReservation/confirmer" $commercant.Jeton
Verifier 'confirmer la reservation' ($r.Statut -eq 200) $r.Texte
$r = Appeler POST "/api/commandes?reservationId=$idReservation" $client.Jeton @{ numeroCommande = "CMD-$suffixe"; montantTotal = 0.001 }
Verifier "le montant vient de l'offre : 2 x 4.5 = 9" ($r.Statut -eq 201 -and $r.Corps.montantTotal -eq 9) "montant = $($r.Corps.montantTotal) $($r.Texte)"

Write-Host '6. Annulation : ms-reservations -> ms-collecte (RabbitMQ)'
$r = Appeler PUT "/api/reservations/$idReservation/annuler" $client.Jeton @{ motif = 'test'; annulePar = 'client' }
Verifier 'annuler la reservation' ($r.Statut -eq 200) $r.Texte
$q = Paniers
Verifier "les paniers reviennent dans l'offre : 1 -> 3" ($q -eq 3) "paniers = $q"
Start-Sleep -Seconds 3
$creneau = Appeler POST '/api/creneaux' $commercant.Jeton @{
    dateDebut = (Get-Date).ToUniversalTime().AddMinutes(5).ToString('yyyy-MM-ddTHH:mm:ssZ')
    dateFin = (Get-Date).ToUniversalTime().AddHours(3).ToString('yyyy-MM-ddTHH:mm:ssZ'); capaciteMax = 5
}
if ($creneau.Statut -ne 201) { Arreter "creation du creneau : $($creneau.Texte)" }
$idCreneau = $creneau.Corps.idCreneau
$r = Appeler POST '/api/collectes' $commercant.Jeton @{
    type = 'COMMANDE'; idReservation = $idReservation; idBeneficiaire = $client.Id; idCommercant = $commercant.Id; idCreneau = $idCreneau
}
Verifier 'ms-collecte connait la reservation et son annulation (409)' ($r.Statut -eq 409) "HTTP $($r.Statut) : les messages RabbitMQ ne sont pas arrives"

Write-Host '7. Don : ms-dons -> ms-stocks (Feign) et -> ms-collecte (RabbitMQ)'
$don = Appeler POST '/api/dons' $commercant.Jeton @{
    titre = "Croissants $suffixe"; description = 'Test'; quantite = 2; unite = 'pieces'; donateurId = $commercant.Id; idArticleStock = $idArticle
}
if ($don.Statut -ne 201) { Arreter "creation du don : $($don.Texte)" }
$q = Stock
Verifier 'donner 2 articles : stock 4 -> 2' ($q -eq 2) "stock = $q"
$r = Appeler PUT "/api/dons/$($don.Corps.id)/reserver" $association.Jeton @{ beneficiaireNom = 'Association test' }
Verifier "l'association reserve le don" ($r.Statut -eq 200 -and $r.Corps.reserveParId -eq $association.Id) $r.Texte
$collecte = @{ type = 'DON'; idAttributionDon = $r.Corps.idAttributionDon; idBeneficiaire = 'quelqu-un-d-autre'; idCommercant = $commercant.Id; idCreneau = $idCreneau }
Start-Sleep -Seconds 3
$r = Appeler POST '/api/collectes' $commercant.Jeton $collecte
Verifier 'ms-collecte connait deja le beneficiaire du don (409 pour un autre)' ($r.Statut -eq 409) "HTTP $($r.Statut) : le message RabbitMQ n'est pas arrive"
$collecte.idBeneficiaire = $association.Id
$r = Appeler POST '/api/collectes' $association.Jeton $collecte
Verifier "l'association planifie sa collecte" ($r.Statut -eq 201 -and $r.Corps.statut -eq 'PLANIFIEE') $r.Texte

Write-Host '8. Signalement : ms-signalements -> ms-offres et ms-stocks (Feign)'
$signalement = Appeler POST '/api/signalements' $client.Jeton @{
    idOffre = $idOffre; idProduit = $idArticle; type = 'PRODUIT_ABIME'; description = 'Test'; priorite = 'ELEVEE'
}
if ($signalement.Statut -ne 201) { Arreter "creation du signalement : $($signalement.Texte)" }
$idSignalement = $signalement.Corps.idSignalement
$r = Appeler PUT "/api/signalements/$idSignalement/traiter" $client.Jeton @{ decision = 'ACCEPTE' }
Verifier 'un client ne traite pas un signalement : 403' ($r.Statut -eq 403) $r.Texte
$traitement = Appeler PUT "/api/signalements/$idSignalement/traiter" $admin.Jeton @{ decision = 'ACCEPTE' }
Verifier "l'admin accepte le signalement" ($traitement.Statut -eq 200) $traitement.Texte
$actions = "/api/traitements/$($traitement.Corps.idTraitement)/actions"
$r = Appeler POST $actions $admin.Jeton @{ typeAction = 'SUSPENDRE_OFFRE'; idEntiteCible = $idOffre; motif = 'Test' }
$statut = (Appeler GET "/api/offres/$idOffre").Corps.statut
Verifier "l'offre est suspendue" ($r.Corps.statut -eq 'EXECUTEE' -and $statut -eq 'SUSPENDUE') "action = $($r.Corps.statut), offre = $statut $($r.Texte)"
$r = Appeler POST $actions $admin.Jeton @{ typeAction = 'BLOQUER_LOT'; idEntiteCible = $idArticle; motif = 'Test' }
$statut = (Appeler GET "/api/v1/stocks/$idArticle" $commercant.Jeton).Corps.statut
Verifier 'le lot est bloque' ($r.Corps.statut -eq 'EXECUTEE' -and $statut -eq 'BLOQUE') "action = $($r.Corps.statut), lot = $statut $($r.Texte)"

Write-Host '9. Notifications : tous les services -> ms-notifications (RabbitMQ + MongoDB)'
$types = @()
for ($i = 0; $i -lt 5; $i++) {
    Start-Sleep -Seconds 2
    $types = @((Appeler GET '/api/notifications?taille=50' $client.Jeton).Corps.contenu | Where-Object { $_.message -match "n. $idReservation( |$)" } | ForEach-Object { $_.type })
    if ($types -contains 'ReservationAnnulee') { break }
}
Verifier 'le client est prevenu de la confirmation et de son annulation' ($types -contains 'ReservationConfirmee' -and $types -contains 'ReservationAnnulee') "recu : $($types -join ', ')"
$r = Appeler GET '/api/notifications/non-lues/nombre' $association.Jeton
Verifier "l'association a des notifications non lues" ($r.Corps.nombre -gt 0) $r.Texte
$r = Appeler GET '/api/historique' $client.Jeton
Verifier "l'historique est refuse a un client : 403" ($r.Statut -eq 403) $r.Texte
$r = Appeler GET '/api/historique' $admin.Jeton
Verifier "l'historique est visible par l'admin" ($r.Corps.total -gt 0) $r.Texte

Write-Host '10. Swagger centralise sur la gateway'
foreach ($s in 'ms-stocks','ms-offres','ms-reservations','ms-dons','ms-collecte','ms-signalements','ms-notifications') {
    $r = Appeler GET "/api-docs/$s"
    $n = 0
    if ($r.Corps.paths) { $n = @($r.Corps.paths.PSObject.Properties).Count }
    Verifier "$s : $n chemins documentes" ($r.Statut -eq 200 -and $n -gt 0) $r.Texte
}

if ($script:echecs) { Write-Host "`n$($script:echecs) verification(s) en echec" -ForegroundColor Red } else { Write-Host "`nTout fonctionne." -ForegroundColor Green }
exit $script:echecs
