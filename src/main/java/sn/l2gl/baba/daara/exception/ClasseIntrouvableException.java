package sn.l2gl.baba.daara.exception;

/** Levee quand une recherche par code ne trouve aucune classe. */
public class ClasseIntrouvableException extends DaaraException {
    public ClasseIntrouvableException(String code) {
        super("Aucune classe pour le code : " + code);
    }
}
