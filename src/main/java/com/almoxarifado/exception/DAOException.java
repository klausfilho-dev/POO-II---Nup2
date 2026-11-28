package com.almoxarifado.exception;

/**
 * Erro ao acessar o banco de dados.
 * É uma exceção VERIFICADA (checked): quem chama o DAO é obrigado a tratar.
 */
public class DAOException extends Exception {

    private static final long serialVersionUID = 1L;

    public DAOException(String mensagem, Throwable causa) {
        super(mensagem, causa);
    }
}
