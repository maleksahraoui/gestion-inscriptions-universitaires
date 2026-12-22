package ca.uqam.info.inf5153.domain;

import java.time.LocalDate;

/**
 * Fabrique concrete des sessions d'hiver (du 6 janvier au 23 avril).
 */
public class FabriqueSessionHiver extends FabriqueSession {

    /**
     * Cree la fabrique des sessions d'hiver.
     */
    public FabriqueSessionHiver() {
        super();
    }

    @Override
    public TypeSession getType() {
        return TypeSession.HIVER;
    }

    @Override
    protected Session fabriquer(int annee) {
        return new Session(code(annee, 1),
                LocalDate.of(annee, 1, 6), LocalDate.of(annee, 4, 23));
    }
}
