package ca.uqam.info.inf5153.service.impl;

import ca.uqam.info.inf5153.domain.Etudiant;
import ca.uqam.info.inf5153.domain.GroupeCours;
import ca.uqam.info.inf5153.domain.Inscription;
import ca.uqam.info.inf5153.domain.RegleInscriptionException;
import ca.uqam.info.inf5153.service.InscriptionService;
import java.time.Clock;
import java.time.LocalDate;
import java.util.Objects;

/**
 * Refuse une inscription apres la date limite d'inscription de la session.
 */
public class DateLimiteInscription extends DecorateurInscription {
    private final int joursApresDebut;
    private final Clock horloge;

    /**
     * Cree le decorateur.
     *
     * @param service service a decorer
     * @param joursApresDebut nombre de jours apres le debut de la session pour s'inscrire
     * @param horloge horloge donnant la date du jour
     */
    public DateLimiteInscription(InscriptionService service, int joursApresDebut,
                                 Clock horloge) {
        super(service);
        this.joursApresDebut = joursApresDebut;
        this.horloge = Objects.requireNonNull(horloge, "horloge");
    }

    @Override
    public Inscription inscrire(Etudiant e, GroupeCours gc) {
        LocalDate limite = gc.getSession().getDateDebut().plusDays(joursApresDebut);
        if (LocalDate.now(horloge).isAfter(limite)) {
            throw new RegleInscriptionException("La date limite d'inscription a la session "
                    + gc.getSession().getCodeSession() + " etait le " + limite);
        }
        return super.inscrire(e, gc);
    }
}
