package br.ufms.zycle.model.dao;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public final class ConexaoBD {
    private static final String URL = "jdbc:sqlite:data/zycle.db";
    private static boolean inicializado;

    private ConexaoBD() {
    }

    public static synchronized void inicializar() {
        if (inicializado) {
            return;
        }
        try {
            Class.forName("org.sqlite.JDBC");
            Files.createDirectories(Path.of("data"));
            try (Connection conexao = abrirConexaoInterna()) {
                InicializadorBD.criarEstruturaEPopular(conexao);
            }
            inicializado = true;
        } catch (ClassNotFoundException e) {
            throw new IllegalStateException("Driver SQLite JDBC não encontrado em lib/.", e);
        } catch (IOException | SQLException e) {
            throw new IllegalStateException("Não foi possível inicializar o banco de dados SQLite.", e);
        }
    }

    public static Connection abrirConexao() throws SQLException {
        inicializar();
        return abrirConexaoInterna();
    }

    private static Connection abrirConexaoInterna() throws SQLException {
        Connection conexao = DriverManager.getConnection(URL);
        try (Statement statement = conexao.createStatement()) {
            statement.execute("PRAGMA foreign_keys = ON");
        }
        return conexao;
    }
}
