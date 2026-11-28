package com.almoxarifado.dao;

import com.almoxarifado.exception.DAOException;
import com.almoxarifado.model.Funcionario;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * Operações de banco de Funcionario.
 * Os dados ficam em duas tabelas (pessoa + funcionario), por isso
 * inclusão e alteração usam TRANSAÇÃO: ou grava as duas, ou nenhuma (rollback).
 */
public class FuncionarioDAO implements CrudDAO<Funcionario> {

    private static final String SELECT_BASE =
            "SELECT p.id, p.nome, p.matricula, f.funcao"
                    + " FROM pessoa p JOIN funcionario f ON f.id = p.id";

    @Override
    public void inserir(Funcionario func) throws DAOException {
        final String sqlPessoa = "INSERT INTO pessoa (nome, matricula) VALUES (?, ?)";
        final String sqlFunc = "INSERT INTO funcionario (id, funcao) VALUES (?, ?)";

        try (Connection con = Conexao.getConnection()) {
            con.setAutoCommit(false);
            try (PreparedStatement psPessoa = con.prepareStatement(sqlPessoa, Statement.RETURN_GENERATED_KEYS);
                 PreparedStatement psFunc = con.prepareStatement(sqlFunc)) {

                psPessoa.setString(1, func.getNome());
                psPessoa.setString(2, func.getMatricula());
                psPessoa.executeUpdate();

                try (ResultSet chaves = psPessoa.getGeneratedKeys()) {
                    if (!chaves.next()) {
                        throw new SQLException("O banco não retornou o id da pessoa.");
                    }
                    func.setId(chaves.getInt(1));
                }

                psFunc.setInt(1, func.getId());
                psFunc.setString(2, func.getFuncao());
                psFunc.executeUpdate();

                con.commit();
            } catch (SQLException e) {
                con.rollback(); // desfaz tudo se uma das tabelas falhar
                throw e;
            }
        } catch (SQLException e) {
            throw new DAOException(traduzirErro("incluir", e), e);
        }
    }

    @Override
    public void alterar(Funcionario func) throws DAOException {
        final String sqlPessoa = "UPDATE pessoa SET nome = ?, matricula = ? WHERE id = ?";
        final String sqlFunc = "UPDATE funcionario SET funcao = ? WHERE id = ?";

        try (Connection con = Conexao.getConnection()) {
            con.setAutoCommit(false);
            try (PreparedStatement psPessoa = con.prepareStatement(sqlPessoa);
                 PreparedStatement psFunc = con.prepareStatement(sqlFunc)) {

                psPessoa.setString(1, func.getNome());
                psPessoa.setString(2, func.getMatricula());
                psPessoa.setInt(3, func.getId());
                psPessoa.executeUpdate();

                psFunc.setString(1, func.getFuncao());
                psFunc.setInt(2, func.getId());
                psFunc.executeUpdate();

                con.commit();
            } catch (SQLException e) {
                con.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new DAOException(traduzirErro("alterar", e), e);
        }
    }

    @Override
    public void excluir(int id) throws DAOException {
        // apagar a pessoa apaga o funcionário junto (ON DELETE CASCADE)
        final String sql = "DELETE FROM pessoa WHERE id = ?";
        try (Connection con = Conexao.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DAOException("Erro ao excluir funcionário: " + e.getMessage(), e);
        }
    }

    @Override
    public Funcionario buscarPorId(int id) throws DAOException {
        final String sql = SELECT_BASE + " WHERE p.id = ?";
        try (Connection con = Conexao.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? montar(rs) : null;
            }
        } catch (SQLException e) {
            throw new DAOException("Erro ao buscar funcionário: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Funcionario> listarTodos() throws DAOException {
        final String sql = SELECT_BASE + " ORDER BY p.nome";
        List<Funcionario> lista = new ArrayList<>();
        try (Connection con = Conexao.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(montar(rs));
            }
        } catch (SQLException e) {
            throw new DAOException("Erro ao listar funcionários: " + e.getMessage(), e);
        }
        return lista;
    }

    /** true se o funcionário já aparece em algum empréstimo. */
    public boolean possuiEmprestimos(int id) throws DAOException {
        final String sql = "SELECT 1 FROM emprestimo WHERE funcionario_id = ? LIMIT 1";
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

    private Funcionario montar(ResultSet rs) throws SQLException {
        return new Funcionario(
                rs.getInt("id"),
                rs.getString("nome"),
                rs.getString("matricula"),
                rs.getString("funcao"));
    }

    /** Transforma o erro de matrícula repetida numa mensagem amigável. */
    private String traduzirErro(String operacao, SQLException e) {
        if (e.getErrorCode() == 1062) { // código do MySQL para valor duplicado (UNIQUE)
            return "Já existe um funcionário com essa matrícula.";
        }
        return "Erro ao " + operacao + " funcionário: " + e.getMessage();
    }
}
