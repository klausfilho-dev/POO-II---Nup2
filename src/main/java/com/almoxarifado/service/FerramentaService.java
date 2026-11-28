package com.almoxarifado.service;

import com.almoxarifado.dao.FerramentaDAO;
import com.almoxarifado.exception.DAOException;
import com.almoxarifado.exception.RegraNegocioException;
import com.almoxarifado.model.Ferramenta;

import java.util.ArrayList;
import java.util.List;

/**
 * Regras de negócio das ferramentas. A tela chama o service,
 * o service valida e chama o DAO.
 */
public class FerramentaService {

    private final FerramentaDAO dao = new FerramentaDAO();

    /** Inclui (id == 0) ou altera (id > 0) a ferramenta. */
    public void salvar(Ferramenta f) throws RegraNegocioException, DAOException {
        validar(f);
        if (f.getId() == 0) {
            dao.inserir(f);
        } else {
            Ferramenta atual = dao.buscarPorId(f.getId());
            if (atual != null && f.getQuantidadeTotal() < atual.getQuantidadeEmUso()) {
                throw new RegraNegocioException("Há " + atual.getQuantidadeEmUso()
                        + " unidade(s) em uso. A quantidade total não pode ser menor que isso.");
            }
            dao.alterar(f);
        }
    }

    public void excluir(int id) throws RegraNegocioException, DAOException {
        if (dao.possuiEmprestimos(id)) {
            throw new RegraNegocioException("Esta ferramenta tem empréstimos registrados e não pode ser excluída.\n"
                    + "Exclua os empréstimos dela primeiro.");
        }
        dao.excluir(id);
    }

    public List<Ferramenta> listarTodas() throws DAOException {
        return dao.listarTodos();
    }

    public List<Ferramenta> buscarPorNome(String trecho) throws DAOException {
        return dao.buscarPorNome(trecho == null ? "" : trecho.trim());
    }

    /** Só as ferramentas que têm pelo menos uma unidade disponível. */
    public List<Ferramenta> listarDisponiveis() throws DAOException {
        List<Ferramenta> disponiveis = new ArrayList<>();
        for (Ferramenta f : dao.listarTodos()) {
            if (f.isDisponivel()) {
                disponiveis.add(f);
            }
        }
        return disponiveis;
    }

    private void validar(Ferramenta f) throws RegraNegocioException {
        if (f.getNome() == null || f.getNome().isBlank()) {
            throw new RegraNegocioException("Informe o nome da ferramenta.");
        }
        if (f.getQuantidadeTotal() < 0) {
            throw new RegraNegocioException("A quantidade não pode ser negativa.");
        }
    }
}
