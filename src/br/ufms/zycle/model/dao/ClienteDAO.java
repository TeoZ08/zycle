package br.ufms.zycle.model.dao;

import br.ufms.zycle.model.Cliente;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ClienteDAO {
    public void salvar(Cliente cliente) {
        try (Connection conexao = ConexaoBD.abrirConexao()) {
            salvar(conexao, cliente);
        } catch (SQLException e) {
            if (e.getMessage() != null && e.getMessage().toLowerCase().contains("unique")) {
                throw new IllegalArgumentException("Já existe cliente cadastrado com este CPF.", e);
            }
            throw new IllegalStateException("Não foi possível salvar o cliente.", e);
        }
    }

    void salvar(Connection conexao, Cliente cliente) throws SQLException {
        try (PreparedStatement statement = conexao.prepareStatement("INSERT INTO clientes (cpf, nome, endereco, telefone, email) VALUES (?, ?, ?, ?, ?)")) {
            statement.setString(1, cliente.getCpf());
            statement.setString(2, cliente.getNome());
            statement.setString(3, cliente.getEndereco());
            statement.setString(4, cliente.getTelefone());
            statement.setString(5, cliente.getEmail());
            statement.executeUpdate();
        }
    }

    public Cliente buscarPorCpf(String cpf) {
        try (Connection conexao = ConexaoBD.abrirConexao()) {
            return buscarPorCpf(conexao, cpf);
        } catch (SQLException e) {
            throw new IllegalStateException("Não foi possível consultar o cliente.", e);
        }
    }

    Cliente buscarPorCpf(Connection conexao, String cpf) throws SQLException {
        try (PreparedStatement statement = conexao.prepareStatement("SELECT cpf, nome, endereco, telefone, email FROM clientes WHERE cpf = ?")) {
            statement.setString(1, cpf);
            try (ResultSet resultado = statement.executeQuery()) {
                return resultado.next() ? mapear(resultado) : null;
            }
        }
    }

    public List<Cliente> listar() {
        List<Cliente> clientes = new ArrayList<>();
        try (Connection conexao = ConexaoBD.abrirConexao();
             PreparedStatement statement = conexao.prepareStatement("SELECT cpf, nome, endereco, telefone, email FROM clientes ORDER BY nome");
             ResultSet resultado = statement.executeQuery()) {
            while (resultado.next()) {
                clientes.add(mapear(resultado));
            }
            return clientes;
        } catch (SQLException e) {
            throw new IllegalStateException("Não foi possível listar os clientes.", e);
        }
    }

    private Cliente mapear(ResultSet resultado) throws SQLException {
        return new Cliente(resultado.getString("cpf"), resultado.getString("nome"), resultado.getString("endereco"),
                resultado.getString("telefone"), resultado.getString("email"));
    }
}
