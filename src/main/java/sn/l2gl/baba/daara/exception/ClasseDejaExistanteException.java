package sn.l2gl.baba.daara.exception;

/** Levee quand on insere une classe dont le code existe deja. */
public class ClasseDejaExistanteException extends DaaraException {
    public ClasseDejaExistanteException(String code) {
        super("Le code classe " + code + " existe deja");
    }
}
