package sn.l2gl.baba.daara.exception;

/** Levee quand une recherche par id ne trouve aucune progression. */
public class ProgressionIntrouvableException extends DaaraException {
    public ProgressionIntrouvableException(Long id) {
        super("Aucune progression pour l'id : " + id);
    }
}
