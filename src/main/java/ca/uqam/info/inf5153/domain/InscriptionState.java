package ca.uqam.info.inf5153.domain;

import java.time.LocalDate;
import java.util.Optional;

interface InscriptionState {
    boolean estActive();

    Optional<LocalDate> getDateAbandon();

    InscriptionState abandonner(LocalDate dateInscription, LocalDate dateAbandon);

    void validerNote(double note);
}
