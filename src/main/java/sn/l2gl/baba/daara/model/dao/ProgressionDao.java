package sn.l2gl.baba.daara.model.dao;

import org.hibernate.Session;
import org.hibernate.Transaction;
import sn.l2gl.baba.daara.exception.ProgressionIntrouvableException;
import sn.l2gl.baba.daara.exception.ProgressionInvalideException;
import sn.l2gl.baba.daara.model.models.Progression;
import sn.l2gl.baba.daara.util.HibernateUtil;

import java.util.List;
import java.util.Optional;

/** Acces aux donnees pour l'entite Progression. Les exceptions metier sont levees ici. */
public class ProgressionDao implements Dao<Progression, Long> {

    private Session ouvrir() {
        return HibernateUtil.getSessionFactory().openSession();
    }

    /**
     * Verifie la coherence d'une progression :
     * talibe renseigne, sourate non vide, nombre de versets >= 0.
     */
    private void valider(Progression p) {
        if (p.getTalibe() == null) {
            throw new ProgressionInvalideException("Le talibe doit etre renseigne.");
        }
        if (p.getSourate() == null || p.getSourate().trim().isEmpty()) {
            throw new ProgressionInvalideException("La sourate ne doit pas etre vide.");
        }
        if (p.getNombreVersets() < 0) {
            throw new ProgressionInvalideException("Le nombre de versets doit etre >= 0.");
        }
    }

    /** Insere une nouvelle progression apres validation (cle auto-generee, pas de doublon possible). */
    @Override
    public Progression inserer(Progression entity) {
        valider(entity);
        try (Session session = ouvrir()) {
            Transaction tx = session.beginTransaction();
            session.persist(entity);
            tx.commit();
            return entity;
        }
    }

    /** Recherche UNIQUE : une progression par son id (cle primaire). */
    @Override
    public Optional<Progression> trouver(Long id) {
        try (Session session = ouvrir()) {
            return Optional.ofNullable(session.find(Progression.class, id));
        }
    }

    /** Recherche unique qui leve une exception si la progression est absente. */
    public Progression trouverObligatoire(Long id) {
        return trouver(id)
                .orElseThrow(() -> new ProgressionIntrouvableException(id));
    }

    /** Liste toutes les progressions, les plus recentes d'abord. */
    @Override
    public List<Progression> listerTous() {
        try (Session session = ouvrir()) {
            return session.createQuery(
                    "from Progression order by dateEvaluation desc", Progression.class).list();
        }
    }

    /** Met a jour une progression existante apres validation. */
    @Override
    public Optional<Progression> modifier(Progression entity) {
        valider(entity);
        trouverObligatoire(entity.getId());
        try (Session session = ouvrir()) {
            Transaction tx = session.beginTransaction();
            Progression progression = session.merge(entity);
            tx.commit();
            return Optional.of(progression);
        }
    }

    /** Supprime la progression identifiee par son id. */
    @Override
    public boolean supprimer(Long id) {
        Progression progression = trouverObligatoire(id);
        try (Session session = ouvrir()) {
            Transaction tx = session.beginTransaction();
            session.remove(session.merge(progression));
            tx.commit();
            return true;
        }
    }

    /** Recherche PAR CRITERE : progressions d'un talibe donne, les plus recentes d'abord. */
    public List<Progression> listerParTalibe(String matricule) {
        try (Session session = ouvrir()) {
            return session.createQuery(
                            "from Progression p where p.talibe.matricule = :m"
                                    + " order by p.dateEvaluation desc",
                            Progression.class)
                    .setParameter("m", matricule)
                    .list();
        }
    }
}
