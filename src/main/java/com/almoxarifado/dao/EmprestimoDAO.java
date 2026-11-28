package com.almoxarifado.dao;

import com.almoxarifado.exception.DAOException;
import com.almoxarifado.model.Emprestimo;
import com.almoxarifado.model.Ferramenta;
import com.almoxarifado.model.Funcionario;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Operações de banco da tabela "emprestimo" (retiradas e devoluções).
 */
public class EmprestimoDAO implements CrudDAO<Emprestimo> {

    private static final String SELECT_BASE =
            "SELECT e.id, e.data_retirada, e.data_devolucao,"
                    + " fe.id AS fer_id, fe.nome AS fer_nome, fe.descricao AS fer_desc, fe.quantidade_total,"
                    + " p.id AS func_id, p.nome AS func_nome, p.matricula, fu.funcao"
                    + " FROM emprestimo e"
                    + " JOIN ferramenta fe ON fe.id = e.ferramenta_id"
                    + " JOIN funcionario fu ON fu.id = e.funcionario_id"
                    + " JOIN pessoa p ON p.id = fu.id";

    @Override
    public void inserir(Emprestimo emp) throws DAOException {
        final String sql = "INSERT INTO emprestimo (ferramenta_id, funcionario_id, data_retirada, data_devolucao)"
                + " VALUES (?, ?, ?, ?)";
        try (Connection con = Conexao.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            preencher(ps, emp);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DAOException("Erro ao registrar retirada: " + e.getMessage(), e);
        }
    }

    @Override
    public void alterar(Emprestimo emp) throws DAOException {
        final String sql = "UPDATE emprestimo SET ferramenta_id = ?, funcionario_id = ?,"
                + " data_retirada = ?, data_devolucao = ? WHERE id = ?";
        try (Connection con = Conexao.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            preencher(ps, emp);
            ps.setInt(5, emp.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DAOException("Erro ao alterar empréstimo: " + e.getMessage(), e);
        }
    }

    /** Registra a devolução: só preenche a data de devolução. */
    public void registrarDevolucao(int id, LocalDate dataDevolucao) throws DAOException {
        final String sql = "UPDATE emprestimo SET data_devolucao = ? WHERE id = ?";
        try (Connection con = Conexao.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setDate(1, Date.valueOf(dataDevolucao));
            ps.setInt(2, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DAOException("Erro ao registrar devolução: " + e.getMessage(), e);
        }
    }

    @Override
    public void excluir(int id) throws DAOException {
        final String sql = "DELETE FROM emprestimo WHERE id = ?";
        try (Connection con = Conexao.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DAOException("Erro ao excluir empréstimo: " + e.getMessage(), e);
        }
    }

    @Override
    public Emprestimo buscarPorId(int id) throws DAOException {
        List<Emprestimo> lista = listar(SELECT_BASE + " WHERE e.id = " + id);
        return lista.isEmpty() ? null : lista.get(0);
    }

    @Override
    public List<Emprestimo> listarTodos() throws DAOException {
        return listar(SELECT_BASE + " ORDER BY e.data_retirada DESC, e.id DESC");
    }

    /** Ferramentas que estão com algum funcionário agora (sem devolução). */
    public List<Emprestimo> listarEmAberto() throws DAOException {
        return listar(SELECT_BASE + " WHERE e.data_devolucao IS NULL ORDER BY p.nome, fe.nome");
    }

    private List<Emprestimo> listar(String sql) throws DAOException {
        List<Emprestimo> lista = new ArrayList<>();
        try (Connection con = Conexao.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(montar(rs));
            }
        } catch (SQLException e) {
            throw new DAOException("Erro ao consultar empréstimos: " + e.getMessage(), e);
        }
        return lista;
    }

    private void preencher(PreparedStatement ps, Emprestimo emp) throws SQLException {
        ps.setInt(1, emp.getFerramenta().getId());
        ps.setInt(2, emp.getFuncionario().getId());
        ps.setDate(3, Date.valueOf(emp.getDataRetirada()));
        if (emp.getDataDevolucao() == null) {
            ps.setNull(4, Types.DATE);
        } else {
            ps.setDate(4, Date.valueOf(emp.getDataDevolucao()));
        }
    }

    private Emprestimo montar(ResultSet rs) throws SQLException {
        Ferramenta ferramenta = new Ferramenta(
                rs.getInt("fer_id"), rs.getString("fer_nome"), rs.getString("fer_desc"),
                rs.getInt("quantidade_total"), 0);
        Funcionario funcionario = new Funcionario(
                rs.getInt("func_id"), rs.getString("func_nome"),
                rs.getString("matricula"), rs.getString("funcao"));
        Date devolucao = rs.getDate("data_devolucao");
        return new Emprestimo(
                rs.getInt("id"),
                ferramenta,
                funcionario,
                rs.getDate("data_retirada").toLocalDate(),
                devolucao == null ? null : devolucao.toLocalDate());
    }
}
