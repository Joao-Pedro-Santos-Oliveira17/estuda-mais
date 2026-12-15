package br.edu.ifrn.estuda_mais.exception;

/** Violação de uma regra do sistema (a mensagem é exibida ao usuário). */
public class RegraDeNegocioException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public RegraDeNegocioException(String mensagem) {
        super(mensagem);
    }
}