package sn.l2gl.baba.daara.exception;

/** Exception de base de l'application : toutes les exceptions metier en heritent. */
public class DaaraException extends RuntimeException {
    public DaaraException(String message) {
        super(message);
    }
}
