package sn.l2gl.baba.daara.exception;

/** Levee quand on insere un maitre dont le matricule existe deja. */
public class MaitreDejaExistantException extends DaaraException {
    public MaitreDejaExistantException(String matricule) {
        super("Le matricule maitre " + matricule + " existe deja");
    }
}
