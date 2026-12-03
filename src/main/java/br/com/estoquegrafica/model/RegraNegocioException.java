package br.com.estoquegrafica.model;

/** Violação de regra de negócio; a mensagem é exibida diretamente ao usuário. */
public class RegraNegocioException extends RuntimeException {
    public RegraNegocioException(String mensagem) { super(mensagem); }
}
