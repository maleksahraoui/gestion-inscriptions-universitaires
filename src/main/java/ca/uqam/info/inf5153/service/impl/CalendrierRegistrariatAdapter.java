package ca.uqam.info.inf5153.service.impl;

import ca.uqam.info.inf5153.domain.AnneeUniversitaire;
import ca.uqam.info.inf5153.domain.Session;
import ca.uqam.info.inf5153.externe.CalendrierRegistrariat;
import ca.uqam.info.inf5153.service.SessionService;
import java.time.Clock;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Adaptateur entre le calendrier du Registrariat et {@link SessionService}.
 *
 * <p>Le calendrier donne des chaines (dates AAAA-MM-JJ, trimestres comme A2026).
 * Cette classe les convertit en objets {@link Session}.</p>
 */
public class CalendrierRegistrariatAdapter implements SessionService {
    private final CalendrierRegistrariat calendrier;
    private final Clock horloge;

    /**
     * Cree l'adaptateur.
     *
     * @param calendrier calendrier du Registrariat
     * @param horloge horloge donnant la date du jour
     */
    public CalendrierRegistrariatAdapter(CalendrierRegistrariat calendrier, Clock horloge) {
        this.calendrier = Objects.requireNonNull(calendrier, "calendrier");
        this.horloge = Objects.requireNonNull(horloge, "horloge");
    }

    @Override
    public Session getSessionCourante() {
        String date = LocalDate.now(horloge).toString();
        String trimestre = calendrier.trimestreActif(date);
        if (trimestre == null) {
            throw new IllegalStateException("Aucune session en cours le " + date);
        }
        return convertir(trimestre);
    }

    @Override
    public List<Session> getSessionsAnneeCourante() {
        return getSessionsAnnee(getSessionCourante().getAnneeUniversitaire());
    }

    @Override
    public List<Session> getSessionsAnnee(AnneeUniversitaire annee) {
        Objects.requireNonNull(annee, "annee");
        List<Session> sessions = new ArrayList<>();
        for (String trimestre : calendrier.trimestresAnnee(annee.getAnneeDebut())) {
            sessions.add(convertir(trimestre));
        }
        return sessions;
    }

    // Ex. : "A2026" devient la session 20263
    private Session convertir(String trimestre) {
        int annee = Integer.parseInt(trimestre.substring(1));
        int chiffre;
        if (trimestre.startsWith("H")) {
            chiffre = 1;
        } else if (trimestre.startsWith("E")) {
            chiffre = 2;
        } else {
            chiffre = 3;
        }
        LocalDate debut = LocalDate.parse(calendrier.debutTrimestre(trimestre));
        LocalDate fin = LocalDate.parse(calendrier.finTrimestre(trimestre));
        return new Session(annee * 10 + chiffre, debut, fin);
    }
}
