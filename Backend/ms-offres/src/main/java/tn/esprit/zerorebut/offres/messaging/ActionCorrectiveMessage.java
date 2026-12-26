package tn.esprit.zerorebut.offres.messaging;

/** Message envoyé par MS6 · Signalements sur la routing key signalement.action-corrective. */
public record ActionCorrectiveMessage(
        Long idSignalement,
        String typeAction,
        Long idOffre,
        String motif
) {
}
