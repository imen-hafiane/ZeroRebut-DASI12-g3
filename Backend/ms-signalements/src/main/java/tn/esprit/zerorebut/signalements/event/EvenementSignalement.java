package tn.esprit.zerorebut.signalements.event;

import tn.esprit.zerorebut.signalements.domain.*;

import java.time.LocalDateTime;

public sealed interface EvenementSignalement {

    record SignalementSoumis(Long idSignalement, String idUtilisateur, TypeSignalement type,
                             Priorite priorite, LocalDateTime dateSignalement) implements EvenementSignalement {}

    record SignalementTraite(Long idSignalement, String idUtilisateur, Long idTraitement,
                             Decision decision, LocalDateTime dateTraitement) implements EvenementSignalement {}

    record ActionCorrectiveDemandee(Long idSignalement, Long idTraitement, Long idAction, TypeAction typeAction,
                                    Long idEntiteCible, LocalDateTime dateAction) implements EvenementSignalement {}
}
