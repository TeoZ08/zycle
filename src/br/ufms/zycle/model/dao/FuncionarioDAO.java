package br.ufms.zycle.model.dao;

import br.ufms.zycle.model.Funcionario;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class FuncionarioDAO {
    public Funcionario autenticar(String login, String senha) {
        String sql = "SELECT matricula, cpf, nome, endereco, telefone, email, data_contratacao, tipo_permissao, login, senha_hash, senha_salt "
                + "FROM funcionarios WHERE lower(login) = lower(?)";
        try (Connection conexao = ConexaoBD.abrirConexao();
             PreparedStatement statement = conexao.prepareStatement(sql)) {
            statement.setString(1, login);
            try (ResultSet resultado = statement.executeQuery()) {
                if (!resultado.next() || !SenhaSegura.verificar(senha, resultado.getString("senha_hash"), resultado.getString("senha_salt"))) {
                    return null;
                }
                return mapear(resultado);
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Não foi possível consultar os funcionários.", e);
        }
    }

    public Funcionario buscarPorMatricula(String matricula) {
        try (Connection conexao = ConexaoBD.abrirConexao()) {
            return buscarPorMatricula(conexao, matricula);
        } catch (SQLException e) {
            throw new IllegalStateException("Não foi possível consultar o funcionário.", e);
        }
    }

    Funcionario buscarPorMatricula(Connection conexao, String matricula) throws SQLException {
        try (PreparedStatement statement = conexao.prepareStatement("SELECT matricula, cpf, nome, endereco, telefone, email, "
                + "data_contratacao, tipo_permissao, login FROM funcionarios WHERE matricula = ?")) {
            statement.setString(1, matricula);
            try (ResultSet resultado = statement.executeQuery()) {
                return resultado.next() ? mapear(resultado) : null;
            }
        }
    }

    private Funcionario mapear(ResultSet resultado) throws SQLException {
        return new Funcionario(
                resultado.getString("matricula"), resultado.getString("cpf"), resultado.getString("nome"),
                resultado.getString("endereco"), resultado.getString("telefone"), resultado.getString("email"),
                resultado.getString("data_contratacao"), resultado.getString("tipo_permissao"), resultado.getString("login"));
    }
}
