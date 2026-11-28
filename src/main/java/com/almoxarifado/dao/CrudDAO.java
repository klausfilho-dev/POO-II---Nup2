package com.almoxarifado.dao;

import com.almoxarifado.exception.DAOException;

import java.util.List;

/**
 * INTERFACE genérica com as 4 operações de banco exigidas:
 * inclusão, alteração, exclusão e consulta.
 * Todo DAO do sistema implementa este contrato.
 *
 * @param <T> tipo do objeto salvo (Ferramenta, Funcionario, Emprestimo)
 */
public interface CrudDAO<T> {

    void inserir(T objeto) throws DAOException;

    void alterar(T objeto) throws DAOException;

    void excluir(int id) throws DAOException;

    T buscarPorId(int id) throws DAOException;

    List<T> listarTodos() throws DAOException;
}
