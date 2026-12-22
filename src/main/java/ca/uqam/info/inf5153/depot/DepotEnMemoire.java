package ca.uqam.info.inf5153.depot;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Function;

/**
 * Depot en memoire, indexe par la cle extraite de chaque entite.
 *
 * @param <T> type de l'entite
 * @param <K> type de la cle naturelle
 */
public class DepotEnMemoire<T, K> implements Depot<T, K> {
    private final Map<K, T> entites = new LinkedHashMap<>();
    private final Function<T, K> extracteurCle;

    /**
     * Cree un depot vide.
     *
     * @param extracteurCle fonction qui donne la cle d'une entite (ex. Cours::getSigle)
     */
    public DepotEnMemoire(Function<T, K> extracteurCle) {
        this.extracteurCle = Objects.requireNonNull(extracteurCle, "extracteurCle");
    }

    @Override
    public void ajouter(T entite) {
        Objects.requireNonNull(entite, "entite");
        K cle = extracteurCle.apply(entite);
        if (entites.containsKey(cle)) {
            throw new IllegalArgumentException("Une entite avec la cle " + cle + " existe deja");
        }
        entites.put(cle, entite);
    }

    @Override
    public Optional<T> trouver(K cle) {
        return Optional.ofNullable(entites.get(cle));
    }

    @Override
    public List<T> lister() {
        return List.copyOf(entites.values());
    }

    @Override
    public boolean supprimer(K cle) {
        return entites.remove(cle) != null;
    }
}
