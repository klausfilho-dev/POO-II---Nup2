package com.almoxarifado.exception;

/**
 * Violação de uma regra do almoxarifado (campo vazio, data inválida, etc.).
 * Exceção verificada; a mensagem é mostrada ao gestor na tela.
 */
public class RegraNegocioException extends Exception {

    private static final long serialVersionUID = 1L;

    public RegraNegocioException(String mensagem) {
        super(mensagem);
    }
}
