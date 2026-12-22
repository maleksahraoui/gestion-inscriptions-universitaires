package ca.uqam.info.inf5153.depot;

import java.util.List;
import java.util.Optional;

/**
 * Abstraction generique du stockage des entites.
 *
 * <p>Remplace les six classes *ServiceImpl d'origine, qui dupliquaient le meme code
 * de gestion de liste.</p>
 *
 * @param <T> type de l'entite
 * @param <K> type de la cle naturelle
 */
public interface Depot<T, K> {
    /**
     * Ajoute une entite.
     *
     * @param entite entite a ajouter
     * @throws IllegalArgumentException si une entite de meme cle existe deja
     */
    void ajouter(T entite);

    /**
     * Cherche une entite par sa cle.
     *
     * @param cle cle recherchee
     * @return l'entite, ou vide si absente
     */
    Optional<T> trouver(K cle);

    /**
     * Liste toutes les entites.
     *
     * @return une liste non modifiable, jamais null (possiblement vide)
     */
    List<T> lister();

    /**
     * Supprime l'entite ayant cette cle.
     *
     * @param cle cle de l'entite a supprimer
     * @return vrai si une entite a ete supprimee
     */
    boolean supprimer(K cle);
}
