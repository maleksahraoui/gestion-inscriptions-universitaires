package ca.uqam.info.inf5153.service.impl;

import ca.uqam.info.inf5153.domain.Inscription;
import ca.uqam.info.inf5153.domain.RegleInscriptionException;
import ca.uqam.info.inf5153.service.InscriptionService;
import java.time.LocalDate;

/**
 * Refuse un abandon apres la date limite d'abandon de la session.
 */
public class DateLimiteAbandon extends DecorateurInscription {
    private final int joursApresDebut;

    /**
     * Cree le decorateur.
     *
     * @param service service a decorer
     * @param joursApresDebut nombre de jours apres le debut de la session pour abandonner
     */
    public DateLimiteAbandon(InscriptionService service, int joursApresDebut) {
        super(service);
        this.joursApresDebut = joursApresDebut;
    }

    @Override
    public void abandonner(Inscription i, LocalDate date) {
        LocalDate limite = i.getSession().getDateDebut().plusDays(joursApresDebut);
        if (date.isAfter(limite)) {
            throw new RegleInscriptionException("La date limite d'abandon a la session "
                    + i.getSession().getCodeSession() + " etait le " + limite);
        }
        super.abandonner(i, date);
    }
}
