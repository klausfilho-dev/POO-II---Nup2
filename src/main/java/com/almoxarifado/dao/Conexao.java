package com.almoxarifado.dao;

import com.almoxarifado.exception.DAOException;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Properties;

/**
 * Fábrica de conexões com o MySQL.
 *
 * - Classe FINAL: não pode ser herdada.
 * - Construtor privado + métodos STATIC: não precisa (nem pode) criar objeto,
 *   basta chamar Conexao.getConnection().
 *
 * Os dados de acesso ficam no arquivo "db.properties", na pasta do projeto.
 * Se o arquivo não existir, usa os valores padrão abaixo.
 */
public final class Conexao {

    private static final String ARQUIVO_CONFIG = "db.properties";

    private static final String URL_PADRAO =
            "jdbc:mysql://localhost:3306/almoxarifado?createDatabaseIfNotExist=true";
    private static final String USUARIO_PADRAO = "root";
    private static final String SENHA_PADRAO = "";

    private static final Properties CONFIG = carregarConfig();

    private Conexao() {
        // impede instanciação
    }

    private static Properties carregarConfig() {
        Properties props = new Properties();
        try (InputStream in = new FileInputStream(ARQUIVO_CONFIG)) {
            props.load(in);
        } catch (IOException e) {
            System.out.println("Arquivo " + ARQUIVO_CONFIG + " não encontrado. Usando configuração padrão.");
        }
        return props;
    }

    public static Connection getConnection() throws DAOException {
        String url = CONFIG.getProperty("db.url", URL_PADRAO);
        String usuario = CONFIG.getProperty("db.usuario", USUARIO_PADRAO);
        String senha = CONFIG.getProperty("db.senha", SENHA_PADRAO);
        try {
            return DriverManager.getConnection(url, usuario, senha);
        } catch (SQLException e) {
            throw new DAOException("Não foi possível conectar ao banco de dados.\n"
                    + "Verifique se o MySQL está rodando e se o arquivo db.properties está correto.\n\n"
                    + "Detalhe: " + e.getMessage(), e);
        }
    }

    /** Cria as tabelas se ainda não existirem. Chamado ao abrir o sistema. */
    public static void criarTabelas() throws DAOException {
        // No MySQL as chaves estrangeiras precisam ser declaradas com FOREIGN KEY
        // (escritas só ao lado da coluna, elas são ignoradas).
        final String[] comandos = {
                "CREATE TABLE IF NOT EXISTS pessoa ("
                        + " id INT AUTO_INCREMENT PRIMARY KEY,"
                        + " nome VARCHAR(150) NOT NULL,"
                        + " matricula VARCHAR(50) NOT NULL UNIQUE)",
                "CREATE TABLE IF NOT EXISTS funcionario ("
                        + " id INT PRIMARY KEY,"
                        + " funcao VARCHAR(100) NOT NULL,"
                        + " FOREIGN KEY (id) REFERENCES pessoa(id) ON DELETE CASCADE)",
                "CREATE TABLE IF NOT EXISTS ferramenta ("
                        + " id INT AUTO_INCREMENT PRIMARY KEY,"
                        + " nome VARCHAR(150) NOT NULL,"
                        + " descricao VARCHAR(255),"
                        + " quantidade_total INT NOT NULL CHECK (quantidade_total >= 0))",
                "CREATE TABLE IF NOT EXISTS emprestimo ("
                        + " id INT AUTO_INCREMENT PRIMARY KEY,"
                        + " ferramenta_id INT NOT NULL,"
                        + " funcionario_id INT NOT NULL,"
                        + " data_retirada DATE NOT NULL,"
                        + " data_devolucao DATE,"
                        + " FOREIGN KEY (ferramenta_id) REFERENCES ferramenta(id),"
                        + " FOREIGN KEY (funcionario_id) REFERENCES funcionario(id),"
                        + " CHECK (data_devolucao IS NULL OR data_devolucao >= data_retirada))"
        };
        try (Connection con = getConnection();
             Statement st = con.createStatement()) {
            for (String sql : comandos) {
                st.execute(sql);
            }
        } catch (SQLException e) {
            throw new DAOException("Erro ao criar as tabelas: " + e.getMessage(), e);
        }
    }
}
