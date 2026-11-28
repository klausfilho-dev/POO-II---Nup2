package com.almoxarifado.service;

import com.almoxarifado.dao.EmprestimoDAO;
import com.almoxarifado.dao.FerramentaDAO;
import com.almoxarifado.exception.DAOException;
import com.almoxarifado.exception.FerramentaIndisponivelException;
import com.almoxarifado.exception.RegraNegocioException;
import com.almoxarifado.model.Emprestimo;
import com.almoxarifado.model.Ferramenta;
import com.almoxarifado.model.Funcionario;

import com.almoxarifado.util.Datas;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * Regras da retirada e devolução de ferramentas.
 */
public class EmprestimoService {

    private final EmprestimoDAO emprestimoDAO = new EmprestimoDAO();
    private final FerramentaDAO ferramentaDAO = new FerramentaDAO();

    /** Registra a retirada de uma ferramenta por um funcionário. */
    public void registrarRetirada(Ferramenta ferramenta, Funcionario funcionario, LocalDate data)
            throws RegraNegocioException, DAOException {

        validarCampos(ferramenta, funcionario, data);
        verificarDisponibilidade(ferramenta.getId());

        Emprestimo emp = new Emprestimo(0, ferramenta, funcionario, data, null);
        emprestimoDAO.inserir(emp);
    }

    /** Registra a devolução de um empréstimo em aberto. */
    public void registrarDevolucao(Emprestimo emp, LocalDate dataDevolucao)
            throws RegraNegocioException, DAOException {

        if (emp == null) {
            throw new RegraNegocioException("Selecione o empréstimo que será devolvido.");
        }
        if (!emp.isEmAberto()) {
            throw new RegraNegocioException("Esta ferramenta já foi devolvida em "
                    + emp.getDataDevolucao().format(Datas.FORMATO) + ".");
        }
        validarDatas(emp.getDataRetirada(), dataDevolucao);
        emprestimoDAO.registrarDevolucao(emp.getId(), dataDevolucao);
    }

    /** Altera um empréstimo já registrado (corrigir data, ferramenta ou funcionário). */
    public void alterar(Emprestimo emp) throws RegraNegocioException, DAOException {
        validarCampos(emp.getFerramenta(), emp.getFuncionario(), emp.getDataRetirada());
        validarDatas(emp.getDataRetirada(), emp.getDataDevolucao());

        Emprestimo original = emprestimoDAO.buscarPorId(emp.getId());
        if (original == null) {
            throw new RegraNegocioException("Empréstimo não encontrado.");
        }
        // Se o empréstimo vai ficar em aberto com outra ferramenta (ou foi reaberto),
        // essa ferramenta precisa ter unidade disponível.
        boolean trocouFerramenta = original.getFerramenta().getId() != emp.getFerramenta().getId();
        boolean reabriu = !original.isEmAberto() && emp.isEmAberto();
        if (emp.isEmAberto() && (trocouFerramenta || reabriu)) {
            verificarDisponibilidade(emp.getFerramenta().getId());
        }
        emprestimoDAO.alterar(emp);
    }

    public void excluir(int id) throws DAOException {
        emprestimoDAO.excluir(id);
    }

    public List<Emprestimo> listarTodos() throws DAOException {
        return emprestimoDAO.listarTodos();
    }

    public List<Emprestimo> listarEmAberto() throws DAOException {
        return emprestimoDAO.listarEmAberto();
    }

    /**
     * Agrupa as ferramentas em uso por funcionário.
     * TreeMap mantém os nomes em ordem alfabética.
     */
    public Map<String, List<Emprestimo>> emUsoPorFuncionario() throws DAOException {
        Map<String, List<Emprestimo>> mapa = new TreeMap<>();
        for (Emprestimo emp : emprestimoDAO.listarEmAberto()) {
            String chave = emp.getFuncionario().getNome() + " - " + emp.getFuncionario().getFuncao();
            mapa.computeIfAbsent(chave, k -> new ArrayList<>()).add(emp);
        }
        return mapa;
    }

    private void verificarDisponibilidade(int ferramentaId) throws RegraNegocioException, DAOException {
        // busca de novo no banco para ter a quantidade atualizada
        Ferramenta atual = ferramentaDAO.buscarPorId(ferramentaId);
        if (atual == null) {
            throw new RegraNegocioException("Ferramenta não encontrada.");
        }
        if (!atual.isDisponivel()) {
            throw new FerramentaIndisponivelException(atual.getNome());
        }
    }

    private void validarCampos(Ferramenta ferramenta, Funcionario funcionario, LocalDate data)
            throws RegraNegocioException {
        if (ferramenta == null) {
            throw new RegraNegocioException("Selecione a ferramenta.");
        }
        if (funcionario == null) {
            throw new RegraNegocioException("Selecione o funcionário.");
        }
        if (data == null) {
            throw new RegraNegocioException("Informe a data da retirada.");
        }
        if (data.isAfter(LocalDate.now())) {
            throw new RegraNegocioException("A data da retirada não pode ser no futuro.");
        }
    }

    private void validarDatas(LocalDate retirada, LocalDate devolucao) throws RegraNegocioException {
        if (devolucao == null) {
            return;
        }
        if (devolucao.isBefore(retirada)) {
            throw new RegraNegocioException("A data de devolução não pode ser antes da data de retirada.");
        }
        if (devolucao.isAfter(LocalDate.now())) {
            throw new RegraNegocioException("A data de devolução não pode ser no futuro.");
        }
    }
}
