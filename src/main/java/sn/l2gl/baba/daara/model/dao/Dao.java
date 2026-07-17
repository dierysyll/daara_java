package sn.l2gl.baba.daara.model.dao;

import java.util.List;
import java.util.Optional;

/**
 * Contrat generique d'un DAO (Data Access Object).
 *
 * @param <T>  type de l'entite
 * @param <ID> type de la cle primaire
 */
public interface Dao<T, ID> {

    /** Insere une nouvelle entite et la retourne. */
    T inserer(T entity);

    /** Recherche une entite par sa cle primaire (recherche UNIQUE). */
    Optional<T> trouver(ID id);

    /** Liste toutes les entites. */
    List<T> listerTous();

    /** Met a jour une entite existante. */
    Optional<T> modifier(T entity);

    /** Supprime l'entite identifiee par id. Retourne true si la suppression a eu lieu. */
    boolean supprimer(ID id);
}
