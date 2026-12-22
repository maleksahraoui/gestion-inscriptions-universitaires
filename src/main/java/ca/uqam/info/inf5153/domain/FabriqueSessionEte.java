package ca.uqam.info.inf5153.domain;

import java.time.LocalDate;

/**
 * Fabrique concrete des sessions d'ete (du 4 mai au 21 aout).
 */
public class FabriqueSessionEte extends FabriqueSession {

    /**
     * Cree la fabrique des sessions d'ete.
     */
    public FabriqueSessionEte() {
        super();
    }

    @Override
    public TypeSession getType() {
        return TypeSession.ETE;
    }

    @Override
    protected Session fabriquer(int annee) {
        return new Session(code(annee, 2),
                LocalDate.of(annee, 5, 4), LocalDate.of(annee, 8, 21));
    }
}
