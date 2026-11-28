package com.almoxarifado.service;

import com.almoxarifado.dao.FuncionarioDAO;
import com.almoxarifado.exception.DAOException;
import com.almoxarifado.exception.RegraNegocioException;
import com.almoxarifado.model.Funcionario;

import java.util.List;

/**
 * Regras de negócio dos funcionários.
 */
public class FuncionarioService {

    private final FuncionarioDAO dao = new FuncionarioDAO();

    /** Inclui (id == 0) ou altera (id > 0) o funcionário. */
    public void salvar(Funcionario func) throws RegraNegocioException, DAOException {
        validar(func);
        if (func.getId() == 0) {
            dao.inserir(func);
        } else {
            dao.alterar(func);
        }
    }

    public void excluir(int id) throws RegraNegocioException, DAOException {
        if (dao.possuiEmprestimos(id)) {
            throw new RegraNegocioException("Este funcionário tem empréstimos registrados e não pode ser excluído.\n"
                    + "Exclua os empréstimos dele primeiro.");
        }
        dao.excluir(id);
    }

    public List<Funcionario> listarTodos() throws DAOException {
        return dao.listarTodos();
    }

    private void validar(Funcionario func) throws RegraNegocioException {
        if (func.getNome() == null || func.getNome().isBlank()) {
            throw new RegraNegocioException("Informe o nome do funcionário.");
        }
        if (func.getMatricula() == null || func.getMatricula().isBlank()) {
            throw new RegraNegocioException("Informe a matrícula do funcionário.");
        }
        if (func.getFuncao() == null || func.getFuncao().isBlank()) {
            throw new RegraNegocioException("Informe a função do funcionário.");
        }
    }
}
