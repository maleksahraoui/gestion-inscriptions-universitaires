package ca.uqam.info.inf5153.service.impl;

import ca.uqam.info.inf5153.domain.Cours;
import ca.uqam.info.inf5153.domain.Etudiant;
import ca.uqam.info.inf5153.domain.GroupeCours;
import ca.uqam.info.inf5153.domain.Inscription;
import ca.uqam.info.inf5153.domain.Programme;
import ca.uqam.info.inf5153.domain.Session;
import ca.uqam.info.inf5153.service.InscriptionService;
import java.time.LocalDate;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * Decorateur de base du service d'inscription (patron Decorator).
 *
 * <p>Il passe tous les appels au service qu'il enveloppe. Chaque sous-classe
 * redefinit seulement la methode ou elle ajoute sa regle.</p>
 */
public abstract class DecorateurInscription implements InscriptionService {
    private final InscriptionService service;

    /**
     * Cree le decorateur.
     *
     * @param service service a envelopper
     */
    protected DecorateurInscription(InscriptionService service) {
        this.service = Objects.requireNonNull(service, "service");
    }

    @Override
    public Inscription inscrire(Etudiant e, GroupeCours gc) {
        return service.inscrire(e, gc);
    }

    @Override
    public void abandonner(Inscription i, LocalDate date) {
        service.abandonner(i, date);
    }

    @Override
    public List<Inscription> getInscriptions(Etudiant e, Session s) {
        return service.getInscriptions(e, s);
    }

    @Override
    public List<Inscription> getInscriptions(GroupeCours gc) {
        return service.getInscriptions(gc);
    }

    @Override
    public List<Inscription> getInscriptionsActives(Session s) {
        return service.getInscriptionsActives(s);
    }

    @Override
    public List<Cours> getCoursProgrammeSessionCourante(Programme p) {
        return service.getCoursProgrammeSessionCourante(p);
    }

    @Override
    public int compterInscritsSessionCourante(GroupeCours gc) {
        return service.compterInscritsSessionCourante(gc);
    }

    @Override
    public Optional<Programme> getProgrammePlusInscritsSessionCourante() {
        return service.getProgrammePlusInscritsSessionCourante();
    }
}
