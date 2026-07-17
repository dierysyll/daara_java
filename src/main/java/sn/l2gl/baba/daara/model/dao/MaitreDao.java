package sn.l2gl.baba.daara.model.dao;

import org.hibernate.Session;
import org.hibernate.Transaction;
import sn.l2gl.baba.daara.exception.MaitreDejaExistantException;
import sn.l2gl.baba.daara.exception.MaitreIntrouvableException;
import sn.l2gl.baba.daara.exception.SuppressionImpossibleException;
import sn.l2gl.baba.daara.model.models.Maitre;
import sn.l2gl.baba.daara.util.HibernateUtil;

import java.util.List;
import java.util.Optional;

/** Acces aux donnees pour l'entite Maitre. Les exceptions metier sont levees ici. */
public class MaitreDao implements Dao<Maitre, String> {

    /** Ouvre une nouvelle session Hibernate a partir de la SessionFactory. */
    private Session ouvrir() {
        return HibernateUtil.getSessionFactory().openSession();
    }

    /**
     * Insere un nouveau maitre. Leve MaitreDejaExistantException si le matricule existe deja.
     */
    @Override
    public Maitre inserer(Maitre entity) {
        if (trouver(entity.getMatricule()).isPresent()) {
            throw new MaitreDejaExistantException(entity.getMatricule());
        }
        try (Session session = ouvrir()) {
            Transaction tx = session.beginTransaction();
            session.persist(entity);
            tx.commit();
            return entity;
        }
    }

    /** Recherche UNIQUE : un maitre par son matricule (cle primaire). */
    @Override
    public Optional<Maitre> trouver(String matricule) {
        try (Session session = ouvrir()) {
            return Optional.ofNullable(session.find(Maitre.class, matricule));
        }
    }

    /** Recherche unique qui leve une exception si le maitre est absent. */
    public Maitre trouverObligatoire(String matricule) {
        return trouver(matricule)
                .orElseThrow(() -> new MaitreIntrouvableException(matricule));
    }

    /** Liste tous les maitres tries par matricule. */
    @Override
    public List<Maitre> listerTous() {
        try (Session session = ouvrir()) {
            return session.createQuery("from Maitre order by matricule", Maitre.class).list();
        }
    }

    /** Met a jour un maitre existant. Leve MaitreIntrouvableException s'il n'existe pas. */
    @Override
    public Optional<Maitre> modifier(Maitre entity) {
        trouverObligatoire(entity.getMatricule());
        try (Session session = ouvrir()) {
            Transaction tx = session.beginTransaction();
            Maitre maitre = session.merge(entity);
            tx.commit();
            return Optional.of(maitre);
        }
    }

    /**
     * Supprime le maitre identifie par son matricule.
     * REGLE METIER : suppression INTERDITE si le maitre encadre au moins une classe.
     */
    @Override
    public boolean supprimer(String matricule) {
        Maitre maitre = trouverObligatoire(matricule);
        try (Session session = ouvrir()) {
            Long nbClasses = session.createQuery(
                            "select count(c) from Classe c where c.maitre.matricule = :m", Long.class)
                    .setParameter("m", matricule)
                    .getSingleResult();
            if (nbClasses > 0) {
                throw new SuppressionImpossibleException(
                        "Suppression impossible : ce maitre encadre " + nbClasses + " classe(s).");
            }
            Transaction tx = session.beginTransaction();
            session.remove(session.merge(maitre));
            tx.commit();
            return true;
        }
    }

    /** Recherche PAR CRITERE : maitres dont le nom complet contient le texte (insensible a la casse). */
    public List<Maitre> rechercherParNom(String nom) {
        try (Session session = ouvrir()) {
            return session.createQuery(
                            "from Maitre m where lower(m.nomComplet) like lower(:n) order by m.nomComplet",
                            Maitre.class)
                    .setParameter("n", "%" + nom + "%")
                    .list();
        }
    }
}
