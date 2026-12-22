package ca.uqam.info.inf5153.api;

import org.glassfish.hk2.utilities.binding.AbstractBinder;

/**
 * Liaison des dependances injectees par Jersey dans les ressources.
 *
 * <p>Cree une seule base de donnees, la remplit avec les donnees de demonstration
 * et la rend disponible aux ressources par injection ({@code @Inject}).</p>
 */
public class DependencyBinder extends AbstractBinder {

    /**
     * Cree le binder.
     */
    public DependencyBinder() {
        super();
    }

    @Override
    protected void configure() {
        BaseDeDonnees bd = new BaseDeDonnees();
        InitialisationDonnees.init(bd);
        bind(bd).to(BaseDeDonnees.class);
    }
}
