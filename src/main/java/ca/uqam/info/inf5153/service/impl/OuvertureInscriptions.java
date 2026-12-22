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
 * Refuse une inscription avant l'ouverture des inscriptions de la session.
 */
public class OuvertureInscriptions extends DecorateurInscription {
    private final int joursAvantDebut;
    private final Clock horloge;

    /**
     * Cree le decorateur.
     *
     * @param service service a decorer
     * @param joursAvantDebut nombre de jours avant le debut de la session ou les
     *     inscriptions ouvrent
     * @param horloge horloge donnant la date du jour
     */
    public OuvertureInscriptions(InscriptionService service, int joursAvantDebut,
                                 Clock horloge) {
        super(service);
        this.joursAvantDebut = joursAvantDebut;
        this.horloge = Objects.requireNonNull(horloge, "horloge");
    }

    @Override
    public Inscription inscrire(Etudiant e, GroupeCours gc) {
        LocalDate ouverture = gc.getSession().getDateDebut().minusDays(joursAvantDebut);
        if (LocalDate.now(horloge).isBefore(ouverture)) {
            throw new RegleInscriptionException("Les inscriptions a la session "
                    + gc.getSession().getCodeSession() + " ouvrent le " + ouverture);
        }
        return super.inscrire(e, gc);
    }
}
