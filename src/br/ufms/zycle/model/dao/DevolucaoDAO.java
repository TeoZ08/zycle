package br.ufms.zycle.model.dao;

import br.ufms.zycle.model.Devolucao;
import br.ufms.zycle.model.Funcionario;
import br.ufms.zycle.model.Locacao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class DevolucaoDAO {
    private final LocacaoDAO locacaoDAO = new LocacaoDAO();
    private final FuncionarioDAO funcionarioDAO = new FuncionarioDAO();

    int inserir(Connection conexao, Devolucao devolucao) throws SQLException {
        try (PreparedStatement statement = conexao.prepareStatement("INSERT INTO devolucoes "
                + "(codigo_locacao, data_devolucao, situacao_bicicleta, matricula_funcionario) VALUES (?, ?, ?, ?)",
                Statement.RETURN_GENERATED_KEYS)) {
            statement.setInt(1, devolucao.getLocacao().getCodigo());
            statement.setString(2, devolucao.getDataDevolucao().toString());
            statement.setString(3, devolucao.getSituacaoBicicleta());
            statement.setString(4, devolucao.getFuncionario().getMatricula());
            statement.executeUpdate();
            try (ResultSet chaves = statement.getGeneratedKeys()) {
                if (chaves.next()) {
                    return chaves.getInt(1);
                }
            }
        }
        throw new SQLException("Não foi possível obter o código da devolução.");
    }

    Devolucao buscarPorCodigo(Connection conexao, int codigo) throws SQLException {
        try (PreparedStatement statement = conexao.prepareStatement("SELECT codigo, codigo_locacao, data_devolucao, situacao_bicicleta, matricula_funcionario FROM devolucoes WHERE codigo = ?")) {
            statement.setInt(1, codigo);
            try (ResultSet resultado = statement.executeQuery()) {
                return resultado.next() ? mapear(conexao, resultado) : null;
            }
        }
    }

    public List<Devolucao> listar() {
        List<Devolucao> devolucoes = new ArrayList<>();
        try (Connection conexao = ConexaoBD.abrirConexao();
             PreparedStatement statement = conexao.prepareStatement("SELECT codigo, codigo_locacao, data_devolucao, situacao_bicicleta, matricula_funcionario FROM devolucoes ORDER BY codigo DESC");
             ResultSet resultado = statement.executeQuery()) {
            while (resultado.next()) {
                devolucoes.add(mapear(conexao, resultado));
            }
            return devolucoes;
        } catch (SQLException e) {
            throw new IllegalStateException("Não foi possível listar as devoluções.", e);
        }
    }

    private Devolucao mapear(Connection conexao, ResultSet resultado) throws SQLException {
        Locacao locacao = locacaoDAO.buscarPorCodigo(conexao, resultado.getInt("codigo_locacao"));
        Funcionario funcionario = funcionarioDAO.buscarPorMatricula(conexao, resultado.getString("matricula_funcionario"));
        return new Devolucao(resultado.getInt("codigo"), LocalDateTime.parse(resultado.getString("data_devolucao")),
                resultado.getString("situacao_bicicleta"), locacao, funcionario);
    }
}
