package ca.uqam.info.inf5153.domain;

import java.time.LocalDate;

/**
 * Fabrique concrete des sessions d'automne (du 2 septembre au 21 decembre).
 */
public class FabriqueSessionAutomne extends FabriqueSession {

    /**
     * Cree la fabrique des sessions d'automne.
     */
    public FabriqueSessionAutomne() {
        super();
    }

    @Override
    public TypeSession getType() {
        return TypeSession.AUTOMNE;
    }

    @Override
    protected Session fabriquer(int annee) {
        return new Session(code(annee, 3),
                LocalDate.of(annee, 9, 2), LocalDate.of(annee, 12, 21));
    }
}
