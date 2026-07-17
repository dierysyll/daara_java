package sn.l2gl.baba.daara.exception;

/** Levee quand on insere un talibe dont le matricule existe deja. */
public class TalibeDejaExistantException extends DaaraException {
    public TalibeDejaExistantException(String matricule) {
        super("Le matricule talibe " + matricule + " existe deja");
    }
}
