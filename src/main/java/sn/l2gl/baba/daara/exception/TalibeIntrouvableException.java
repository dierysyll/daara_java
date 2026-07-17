package sn.l2gl.baba.daara.exception;

/** Levee quand une recherche par matricule ne trouve aucun talibe. */
public class TalibeIntrouvableException extends DaaraException {
    public TalibeIntrouvableException(String matricule) {
        super("Aucun talibe pour le matricule : " + matricule);
    }
}
