package tn.esprit.zerorebut.collecte.service;

import tn.esprit.zerorebut.collecte.domain.Collecte;
import tn.esprit.zerorebut.collecte.domain.ConfirmationRemise;
import tn.esprit.zerorebut.collecte.domain.CreneauCollecte;
import tn.esprit.zerorebut.collecte.domain.EvenementSortant;
import tn.esprit.zerorebut.collecte.domain.QRCodeRetrait;
import tn.esprit.zerorebut.collecte.domain.TypeCollecte;
import tn.esprit.zerorebut.collecte.dto.Contrats;
import tn.esprit.zerorebut.collecte.mapper.CollecteMapper;
import tn.esprit.zerorebut.collecte.repository.Codes;
import tn.esprit.zerorebut.collecte.repository.Collectes;
import tn.esprit.zerorebut.collecte.repository.Creneaux;
import tn.esprit.zerorebut.collecte.repository.Evenements;
import tn.esprit.zerorebut.collecte.repository.Remises;

import tn.esprit.zerorebut.collecte.domain.StatutCollecte;
import static tn.esprit.zerorebut.collecte.domain.StatutCollecte.*;
import static org.springframework.http.HttpStatus.*;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Objects;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@Transactional
public class CollecteService {
    private final Creneaux creneaux;
    private final Collectes collectes;
    private final Codes codes;
    private final Remises remises;
    private final Evenements evenements;
    private final Jetons jetons;

    CollecteService(Creneaux creneaux, Collectes collectes, Codes codes, Remises remises,
                    Evenements evenements, Jetons jetons) {
        this.creneaux = creneaux;
        this.collectes = collectes;
        this.codes = codes;
        this.remises = remises;
        this.evenements = evenements;
        this.jetons = jetons;
    }

    public CreneauCollecte ouvrir(Contrats.Creneau demande, String commercant) {
        if (!demande.dateFin().isAfter(demande.dateDebut()) || !demande.dateFin().isAfter(Instant.now()))
            throw new ResponseStatusException(BAD_REQUEST, "Dates du créneau invalides");
        CreneauCollecte c = new CreneauCollecte();
        c.dateDebut = demande.dateDebut();
        c.dateFin = demande.dateFin();
        c.capaciteMax = demande.capaciteMax();
        c.idCommercant = commercant;
        return creneaux.save(c);
    }

    /** Créneaux à venir, d'un commerçant ou de tous. */
    public List<CreneauCollecte> creneauxOuverts(String commercant) {
        return commercant == null
                ? creneaux.findByDateFinAfterOrderByDateDebut(Instant.now())
                : creneaux.findByIdCommercantAndDateFinAfterOrderByDateDebut(commercant, Instant.now());
    }

    /** Collectes où l'utilisateur est bénéficiaire ou commerçant ; toutes si utilisateur est null. */
    public List<Contrats.Vue> lister(String utilisateur) {
        List<Collecte> trouvees = utilisateur == null
                ? collectes.findAll(org.springframework.data.domain.Sort.by("id").descending())
                : collectes.findByIdBeneficiaireOrIdCommercantOrderByIdDesc(utilisateur, utilisateur);
        return trouvees.stream().map(CollecteMapper::versVue).toList();
    }

    public Collecte preparer(TypeCollecte type, Long reference, String beneficiaire, String commercant) {
        Collecte c = collectes.findByTypeAndReferenceExterne(type, reference).orElseGet(() -> {
            Collecte nouvelle = new Collecte();
            nouvelle.type = type;
            nouvelle.referenceExterne = reference;
            nouvelle.idBeneficiaire = beneficiaire;
            nouvelle.idCommercant = commercant;
            nouvelle.dateCreation = Instant.now();
            nouvelle.statut = A_PLANIFIER;
            return collectes.save(nouvelle);
        });
        if (!Objects.equals(c.idBeneficiaire, beneficiaire) || !Objects.equals(c.idCommercant, commercant))
            throw conflit("La référence est déjà associée à un autre bénéficiaire ou commerçant");
        return c;
    }

    public Contrats.Vue planifier(Contrats.Planification p) {
        boolean commande = p.type() == TypeCollecte.COMMANDE;
        if (commande != (p.idReservation() != null) || commande == (p.idAttributionDon() != null))
            throw new ResponseStatusException(BAD_REQUEST, "Renseigner uniquement la référence correspondant au type");
        CreneauCollecte plage = creneaux.findLockedById(p.idCreneau()).orElseThrow(() ->
                new ResponseStatusException(NOT_FOUND, "Créneau introuvable"));
        if (plage.idCommercant != null && !plage.idCommercant.equals(p.idCommercant()))
            throw conflit("Ce créneau appartient à un autre commerçant");
        Collecte c = preparer(p.type(), commande ? p.idReservation() : p.idAttributionDon(),
                p.idBeneficiaire(), p.idCommercant());
        if (c.creneau != null && c.creneau.id.equals(plage.id) && c.statut != ANNULEE)
            return CollecteMapper.versVue(c);
        if (c.statut != A_PLANIFIER || plage.placesReservees >= plage.capaciteMax ||
                !plage.dateFin.isAfter(Instant.now()))
            throw conflit("Collecte déjà traitée, créneau complet ou terminé");
        plage.placesReservees++;
        c.creneau = plage;
        c.statut = PLANIFIEE;
        publier("CollectePlanifiee", c);
        return CollecteMapper.versVue(c);
    }

    public Contrats.Vue consulter(Long id) { return CollecteMapper.versVue(charger(id)); }

    public Collecte charger(Long id) {
        return collectes.findLockedById(id).orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "Collecte introuvable"));
    }

    public String code(Long id) {
        Collecte c = charger(id);
        if ((c.statut != PLANIFIEE && c.statut != EN_ATTENTE_RETRAIT) || !c.creneau.dateFin.isAfter(Instant.now()))
            throw conflit("QR indisponible pour cette collecte");
        QRCodeRetrait qr;
        if (c.statut == PLANIFIEE) {
            qr = new QRCodeRetrait();
            qr.nonce = java.util.UUID.randomUUID().toString();
            qr.collecte = c;
            qr.tokenHash = jetons.empreinte(jetons.pour(id, qr.nonce));
            qr.dateGeneration = Instant.now();
            qr.dateExpiration = c.creneau.dateFin;
            codes.save(qr);
            c.statut = EN_ATTENTE_RETRAIT;
        } else {
            qr = codes.findByCollecteId(id).orElseThrow();
        }
        return jetons.pour(id, qr.nonce);
    }

    public Contrats.Vue confirmer(Long id, Contrats.Scan scan) {
        Collecte c = charger(id);
        if (c.statut != EN_ATTENTE_RETRAIT) throw conflit("Collecte non disponible pour remise");
        QRCodeRetrait qr = codes.findByCollecteId(id).orElseThrow();
        Instant maintenant = Instant.now();
        if (qr.utilise || maintenant.isBefore(c.creneau.dateDebut) || !maintenant.isBefore(qr.dateExpiration))
            throw conflit("QR utilisé ou hors créneau");
        if (!jetons.empreinte(scan.token()).equals(qr.tokenHash))
            throw new ResponseStatusException(BAD_REQUEST, "QR incorrect");
        ConfirmationRemise remise = new ConfirmationRemise();
        remise.collecte = c;
        remise.idAgent = scan.idAgent();
        remise.dateRemise = maintenant;
        remise.commentaire = scan.commentaire();
        remises.save(remise);
        qr.utilise = true;
        c.statut = RECUPEREE;
        publier("RemiseConfirmee", c);
        return CollecteMapper.versVue(c);
    }

    public Contrats.Vue annuler(Long id) {
        Collecte c = charger(id);
        if (c.statut == ANNULEE) return CollecteMapper.versVue(c);
        if (c.statut == RECUPEREE || c.statut == NON_RECUPEREE) throw conflit("Collecte terminée");
        if (c.creneau != null) creneaux.findLockedById(c.creneau.id).orElseThrow().placesReservees--;
        c.statut = ANNULEE;
        return CollecteMapper.versVue(c);
    }

    /** Réservation ou don annulé dans MS3 / MS4. Une remise déjà faite ou manquée reste dans l'historique. */
    public void annulerParReference(TypeCollecte type, Long reference) {
        collectes.findByTypeAndReferenceExterne(type, reference)
                .filter(c -> c.statut != RECUPEREE && c.statut != NON_RECUPEREE)
                .ifPresent(c -> annuler(c.id));
    }

    public void cloreCreneaux() {
        List<StatutCollecte> ouverts = List.of(PLANIFIEE, EN_ATTENTE_RETRAIT);
        for (Long id : collectes.idsExpires(ouverts, Instant.now(), org.springframework.data.domain.PageRequest.of(0, 100))) {
            Collecte c = charger(id);
            if (ouverts.contains(c.statut)) {
                c.statut = NON_RECUPEREE;
                publier("CollecteNonRecuperee", c);
            }
        }
    }

    private void publier(String nom, Collecte c) {
        EvenementSortant e = new EvenementSortant();
        e.nom = nom;
        e.idCollecte = c.id;
        e.dateEvenement = Instant.now().truncatedTo(ChronoUnit.MILLIS);
        evenements.save(e);
    }

    private ResponseStatusException conflit(String message) {
        return new ResponseStatusException(CONFLICT, message);
    }
}
