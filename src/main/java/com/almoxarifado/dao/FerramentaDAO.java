package com.almoxarifado.dao;

import com.almoxarifado.exception.DAOException;
import com.almoxarifado.model.Ferramenta;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Operações de banco da tabela "ferramenta".
 * A quantidade em uso é calculada contando os empréstimos sem devolução.
 */
public class FerramentaDAO implements CrudDAO<Ferramenta> {

    /** SQL base reutilizado nas consultas (constante final). */
    private static final String SELECT_BASE =
            "SELECT f.id, f.nome, f.descricao, f.quantidade_total,"
                    + " (SELECT COUNT(*) FROM emprestimo e"
                    + "   WHERE e.ferramenta_id = f.id AND e.data_devolucao IS NULL) AS em_uso"
                    + " FROM ferramenta f";

    @Override
    public void inserir(Ferramenta f) throws DAOException {
        final String sql = "INSERT INTO ferramenta (nome, descricao, quantidade_total) VALUES (?, ?, ?)";
        try (Connection con = Conexao.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, f.getNome());
            ps.setString(2, f.getDescricao());
            ps.setInt(3, f.getQuantidadeTotal());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DAOException("Erro ao incluir ferramenta: " + e.getMessage(), e);
        }
    }

    @Override
    public void alterar(Ferramenta f) throws DAOException {
        final String sql = "UPDATE ferramenta SET nome = ?, descricao = ?, quantidade_total = ? WHERE id = ?";
        try (Connection con = Conexao.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, f.getNome());
            ps.setString(2, f.getDescricao());
            ps.setInt(3, f.getQuantidadeTotal());
            ps.setInt(4, f.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DAOException("Erro ao alterar ferramenta: " + e.getMessage(), e);
        }
    }

    @Override
    public void excluir(int id) throws DAOException {
        final String sql = "DELETE FROM ferramenta WHERE id = ?";
        try (Connection con = Conexao.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DAOException("Erro ao excluir ferramenta: " + e.getMessage(), e);
        }
    }

    @Override
    public Ferramenta buscarPorId(int id) throws DAOException {
        final String sql = SELECT_BASE + " WHERE f.id = ?";
        try (Connection con = Conexao.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? montar(rs) : null;
            }
        } catch (SQLException e) {
            throw new DAOException("Erro ao buscar ferramenta: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Ferramenta> listarTodos() throws DAOException {
        return listar(SELECT_BASE + " ORDER BY f.nome");
    }

    /** Consulta pelo nome (parte do nome; no MySQL o LIKE já ignora maiúsculas/minúsculas). */
    public List<Ferramenta> buscarPorNome(String trecho) throws DAOException {
        final String sql = SELECT_BASE + " WHERE f.nome LIKE ? ORDER BY f.nome";
        List<Ferramenta> lista = new ArrayList<>();
        try (Connection con = Conexao.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, "%" + trecho + "%");
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(montar(rs));
                }
            }
        } catch (SQLException e) {
            throw new DAOException("Erro ao consultar ferramentas: " + e.getMessage(), e);
        }
        return lista;
    }

    /** true se a ferramenta já aparece em algum empréstimo (não pode ser excluída). */
    public boolean possuiEmprestimos(int id) throws DAOException {
        final String sql = "SELECT 1 FROM emprestimo WHERE ferramenta_id = ? LIMIT 1";
        try (Connection con = Conexao.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            throw new DAOException("Erro ao verificar empréstimos: " + e.getMessage(), e);
        }
    }

    private List<Ferramenta> listar(String sql) throws DAOException {
        List<Ferramenta> lista = new ArrayList<>();
        try (Connection con = Conexao.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(montar(rs));
            }
        } catch (SQLException e) {
            throw new DAOException("Erro ao listar ferramentas: " + e.getMessage(), e);
        }
        return lista;
    }

    private Ferramenta montar(ResultSet rs) throws SQLException {
        return new Ferramenta(
                rs.getInt("id"),
                rs.getString("nome"),
                rs.getString("descricao"),
                rs.getInt("quantidade_total"),
                rs.getInt("em_uso"));
    }
}
