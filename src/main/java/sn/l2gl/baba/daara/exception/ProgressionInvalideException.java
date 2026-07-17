package sn.l2gl.baba.daara.exception;

/** Levee quand les donnees d'une progression sont incoherentes
 *  (nombre de versets negatif, sourate vide, talibe non renseigne). */
public class ProgressionInvalideException extends DaaraException {
    public ProgressionInvalideException(String message) {
        super(message);
    }
}
