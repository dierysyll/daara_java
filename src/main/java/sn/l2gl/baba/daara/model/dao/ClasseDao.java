package sn.l2gl.baba.daara.model.dao;

import org.hibernate.Session;
import org.hibernate.Transaction;
import sn.l2gl.baba.daara.exception.ClasseDejaExistanteException;
import sn.l2gl.baba.daara.exception.ClasseIntrouvableException;
import sn.l2gl.baba.daara.exception.SuppressionImpossibleException;
import sn.l2gl.baba.daara.model.models.Classe;
import sn.l2gl.baba.daara.util.HibernateUtil;

import java.util.List;
import java.util.Optional;

/** Acces aux donnees pour l'entite Classe. Les exceptions metier sont levees ici. */
public class ClasseDao implements Dao<Classe, String> {

    private Session ouvrir() {
        return HibernateUtil.getSessionFactory().openSession();
    }

    /** Insere une nouvelle classe. Leve ClasseDejaExistanteException si le code existe deja. */
    @Override
    public Classe inserer(Classe entity) {
        if (trouver(entity.getCode()).isPresent()) {
            throw new ClasseDejaExistanteException(entity.getCode());
        }
        try (Session session = ouvrir()) {
            Transaction tx = session.beginTransaction();
            session.persist(entity);
            tx.commit();
            return entity;
        }
    }

    /** Recherche UNIQUE : une classe par son code (cle primaire). */
    @Override
    public Optional<Classe> trouver(String code) {
        try (Session session = ouvrir()) {
            return Optional.ofNullable(session.find(Classe.class, code));
        }
    }

    /** Recherche unique qui leve une exception si la classe est absente. */
    public Classe trouverObligatoire(String code) {
        return trouver(code)
                .orElseThrow(() -> new ClasseIntrouvableException(code));
    }

    /** Liste toutes les classes triees par code. */
    @Override
    public List<Classe> listerTous() {
        try (Session session = ouvrir()) {
            return session.createQuery("from Classe order by code", Classe.class).list();
        }
    }

    /** Met a jour une classe existante. Leve ClasseIntrouvableException si elle n'existe pas. */
    @Override
    public Optional<Classe> modifier(Classe entity) {
        trouverObligatoire(entity.getCode());
        try (Session session = ouvrir()) {
            Transaction tx = session.beginTransaction();
            Classe classe = session.merge(entity);
            tx.commit();
            return Optional.of(classe);
        }
    }

    /**
     * Supprime la classe identifiee par son code.
     * REGLE METIER : suppression INTERDITE si la classe contient au moins un talibe.
     */
    @Override
    public boolean supprimer(String code) {
        Classe classe = trouverObligatoire(code);
        try (Session session = ouvrir()) {
            Long nbTalibes = session.createQuery(
                            "select count(t) from Talibe t where t.classe.code = :c", Long.class)
                    .setParameter("c", code)
                    .getSingleResult();
            if (nbTalibes > 0) {
                throw new SuppressionImpossibleException(
                        "Suppression impossible : cette classe contient " + nbTalibes + " talibe(s).");
            }
            Transaction tx = session.beginTransaction();
            session.remove(session.merge(classe));
            tx.commit();
            return true;
        }
    }

    /** Recherche PAR CRITERE : classes dont le libelle contient le texte (insensible a la casse). */
    public List<Classe> rechercherParLibelle(String libelle) {
        try (Session session = ouvrir()) {
            return session.createQuery(
                            "from Classe c where lower(c.libelle) like lower(:l) order by c.code",
                            Classe.class)
                    .setParameter("l", "%" + libelle + "%")
                    .list();
        }
    }
}
