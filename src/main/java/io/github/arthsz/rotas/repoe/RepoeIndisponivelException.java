package io.github.arthsz.rotas.repoe;

public class RepoeIndisponivelException extends RuntimeException {

    public RepoeIndisponivelException(String mensagem, Throwable causa) {
        super(mensagem, causa);
    }
}
