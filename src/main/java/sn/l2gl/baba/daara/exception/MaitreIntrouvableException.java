package sn.l2gl.baba.daara.exception;

/** Levee quand une recherche par matricule ne trouve aucun maitre. */
public class MaitreIntrouvableException extends DaaraException {
    public MaitreIntrouvableException(String matricule) {
        super("Aucun maitre pour le matricule : " + matricule);
    }
}
