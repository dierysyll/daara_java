package sn.l2gl.baba.daara.model.dao;

import org.hibernate.Session;
import org.hibernate.Transaction;
import sn.l2gl.baba.daara.exception.TalibeDejaExistantException;
import sn.l2gl.baba.daara.exception.TalibeIntrouvableException;
import sn.l2gl.baba.daara.model.models.Talibe;
import sn.l2gl.baba.daara.util.HibernateUtil;

import java.util.List;
import java.util.Optional;

/** Acces aux donnees pour l'entite Talibe. Les exceptions metier sont levees ici. */
public class TalibeDao implements Dao<Talibe, String> {

    private Session ouvrir() {
        return HibernateUtil.getSessionFactory().openSession();
    }

    /** Insere un nouveau talibe. Leve TalibeDejaExistantException si le matricule existe deja. */
    @Override
    public Talibe inserer(Talibe entity) {
        if (trouver(entity.getMatricule()).isPresent()) {
            throw new TalibeDejaExistantException(entity.getMatricule());
        }
        try (Session session = ouvrir()) {
            Transaction tx = session.beginTransaction();
            session.persist(entity);
            tx.commit();
            return entity;
        }
    }

    /** Recherche UNIQUE : un talibe par son matricule (cle primaire). */
    @Override
    public Optional<Talibe> trouver(String matricule) {
        try (Session session = ouvrir()) {
            return Optional.ofNullable(session.find(Talibe.class, matricule));
        }
    }

    /** Recherche unique qui leve une exception si le talibe est absent. */
    public Talibe trouverObligatoire(String matricule) {
        return trouver(matricule)
                .orElseThrow(() -> new TalibeIntrouvableException(matricule));
    }

    /** Liste tous les talibes tries par nom. */
    @Override
    public List<Talibe> listerTous() {
        try (Session session = ouvrir()) {
            return session.createQuery("from Talibe order by nom", Talibe.class).list();
        }
    }

    /** Met a jour un talibe existant. Leve TalibeIntrouvableException s'il n'existe pas. */
    @Override
    public Optional<Talibe> modifier(Talibe entity) {
        trouverObligatoire(entity.getMatricule());
        try (Session session = ouvrir()) {
            Transaction tx = session.beginTransaction();
            Talibe talibe = session.merge(entity);
            tx.commit();
            return Optional.of(talibe);
        }
    }

    /**
     * Supprime le talibe identifie par son matricule.
     * REGLE METIER : supprimer un talibe supprime aussi TOUTES ses progressions (cascade).
     */
    @Override
    public boolean supprimer(String matricule) {
        Talibe talibe = trouverObligatoire(matricule);
        try (Session session = ouvrir()) {
            Transaction tx = session.beginTransaction();
            // Cascade : suppression prealable des progressions du talibe
            session.createMutationQuery(
                            "delete from Progression p where p.talibe.matricule = :m")
                    .setParameter("m", matricule)
                    .executeUpdate();
            session.remove(session.merge(talibe));
            tx.commit();
            return true;
        }
    }

    /** Recherche PAR CRITERE : talibes dont le nom OU le prenom contient le texte. */
    public List<Talibe> rechercherParNom(String nom) {
        try (Session session = ouvrir()) {
            return session.createQuery(
                            "from Talibe t where lower(t.nom) like lower(:n)"
                                    + " or lower(t.prenom) like lower(:n) order by t.nom",
                            Talibe.class)
                    .setParameter("n", "%" + nom + "%")
                    .list();
        }
    }

    /** Recherche PAR CRITERE : talibes d'une classe donnee. */
    public List<Talibe> listerParClasse(String codeClasse) {
        try (Session session = ouvrir()) {
            return session.createQuery(
                            "from Talibe t where t.classe.code = :c order by t.nom",
                            Talibe.class)
                    .setParameter("c", codeClasse)
                    .list();
        }
    }
}
