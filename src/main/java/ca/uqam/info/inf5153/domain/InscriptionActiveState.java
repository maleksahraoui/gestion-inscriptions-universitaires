package ca.uqam.info.inf5153.domain;

import java.time.LocalDate;
import java.util.Optional;

final class InscriptionActiveState implements InscriptionState {
    @Override
    public boolean estActive() {
        return true;
    }

    @Override
    public Optional<LocalDate> getDateAbandon() {
        return Optional.empty();
    }

    @Override
    public InscriptionState abandonner(LocalDate dateInscription, LocalDate dateAbandon) {
        if (dateAbandon.isBefore(dateInscription)) {
            throw new IllegalArgumentException(
                    "La date d'abandon precede la date d'inscription");
        }
        return new InscriptionAbandonneeState(dateAbandon);
    }

    @Override
    public void validerNote(double note) {
        if (note < 0 || note > 100) {
            throw new IllegalArgumentException("La note doit etre entre 0 et 100");
        }
    }
}
