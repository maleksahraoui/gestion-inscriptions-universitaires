package ca.uqam.info.inf5153.domain;

import java.time.LocalDate;
import java.util.Optional;

final class InscriptionAbandonneeState implements InscriptionState {
    private final LocalDate dateAbandon;

    InscriptionAbandonneeState(LocalDate dateAbandon) {
        this.dateAbandon = dateAbandon;
    }

    @Override
    public boolean estActive() {
        return false;
    }

    @Override
    public Optional<LocalDate> getDateAbandon() {
        return Optional.of(dateAbandon);
    }

    @Override
    public InscriptionState abandonner(LocalDate dateInscription, LocalDate dateAbandon) {
        throw new IllegalStateException("L'inscription est deja abandonnee");
    }

    @Override
    public void validerNote(double note) {
        throw new IllegalStateException("Impossible de noter une inscription abandonnee");
    }
}
