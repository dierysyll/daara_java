package sn.l2gl.baba.daara.exception;

/** Levee quand une suppression est interdite par une relation existante
 *  (maitre encadrant des classes, classe contenant des talibes). */
public class SuppressionImpossibleException extends DaaraException {
    public SuppressionImpossibleException(String message) {
        super(message);
    }
}
