package br.ufms.zycle.model.dao;

import br.ufms.zycle.model.Bicicleta;
import br.ufms.zycle.model.Funcionario;
import br.ufms.zycle.model.Manutencao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class ManutencaoDAO {
    private final BicicletaDAO bicicletaDAO = new BicicletaDAO();
    private final FuncionarioDAO funcionarioDAO = new FuncionarioDAO();

    int inserir(Connection conexao, Manutencao manutencao) throws SQLException {
        try (PreparedStatement statement = conexao.prepareStatement("INSERT INTO manutencoes "
                + "(codigo_bicicleta, motivo, data_inicio, data_previsao_liberacao, data_termino, matricula_funcionario, status) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?)", Statement.RETURN_GENERATED_KEYS)) {
            statement.setString(1, manutencao.getBicicleta().getCodigo());
            statement.setString(2, manutencao.getMotivo());
            statement.setString(3, manutencao.getDataInicio().toString());
            statement.setString(4, manutencao.getDataPrevisaoLiberacao().toString());
            if (manutencao.getDataTermino() == null) {
                statement.setNull(5, java.sql.Types.VARCHAR);
            } else {
                statement.setString(5, manutencao.getDataTermino().toString());
            }
            statement.setString(6, manutencao.getFuncionario().getMatricula());
            statement.setString(7, manutencao.getStatusPersistido());
            statement.executeUpdate();
            try (ResultSet chaves = statement.getGeneratedKeys()) {
                if (chaves.next()) {
                    return chaves.getInt(1);
                }
            }
        }
        throw new SQLException("Não foi possível obter o código da manutenção.");
    }

    public Manutencao buscarPorCodigo(int codigo) {
        try (Connection conexao = ConexaoBD.abrirConexao()) {
            return buscarPorCodigo(conexao, codigo);
        } catch (SQLException e) {
            throw new IllegalStateException("Não foi possível consultar a manutenção.", e);
        }
    }

    Manutencao buscarPorCodigo(Connection conexao, int codigo) throws SQLException {
        try (PreparedStatement statement = conexao.prepareStatement("SELECT codigo, codigo_bicicleta, motivo, data_inicio, data_previsao_liberacao, data_termino, matricula_funcionario, status FROM manutencoes WHERE codigo = ?")) {
            statement.setInt(1, codigo);
            try (ResultSet resultado = statement.executeQuery()) {
                return resultado.next() ? mapear(conexao, resultado) : null;
            }
        }
    }

    public List<Manutencao> listar() {
        return listar(false);
    }

    public List<Manutencao> listarEmAndamento() {
        return listar(true);
    }

    private List<Manutencao> listar(boolean apenasAtivas) {
        String sql = "SELECT codigo, codigo_bicicleta, motivo, data_inicio, data_previsao_liberacao, data_termino, matricula_funcionario, status FROM manutencoes "
                + (apenasAtivas ? "WHERE status = ? " : "") + "ORDER BY codigo DESC";
        List<Manutencao> manutencoes = new ArrayList<>();
        try (Connection conexao = ConexaoBD.abrirConexao();
             PreparedStatement statement = conexao.prepareStatement(sql)) {
            if (apenasAtivas) {
                statement.setString(1, Manutencao.STATUS_EM_ANDAMENTO);
            }
            try (ResultSet resultado = statement.executeQuery()) {
                while (resultado.next()) {
                    manutencoes.add(mapear(conexao, resultado));
                }
            }
            return manutencoes;
        } catch (SQLException e) {
            throw new IllegalStateException("Não foi possível listar as manutenções.", e);
        }
    }

    public boolean existeEmAndamentoParaBicicleta(String codigoBicicleta) {
        try (Connection conexao = ConexaoBD.abrirConexao()) {
            return existeEmAndamentoParaBicicleta(conexao, codigoBicicleta);
        } catch (SQLException e) {
            throw new IllegalStateException("Não foi possível verificar manutenções ativas.", e);
        }
    }

    boolean existeEmAndamentoParaBicicleta(Connection conexao, String codigoBicicleta) throws SQLException {
        try (PreparedStatement statement = conexao.prepareStatement("SELECT EXISTS(SELECT 1 FROM manutencoes WHERE codigo_bicicleta = ? AND status = ?)")) {
            statement.setString(1, codigoBicicleta);
            statement.setString(2, Manutencao.STATUS_EM_ANDAMENTO);
            try (ResultSet resultado = statement.executeQuery()) {
                return resultado.next() && resultado.getInt(1) != 0;
            }
        }
    }

    void concluir(Connection conexao, int codigo, LocalDateTime dataTermino) throws SQLException {
        try (PreparedStatement statement = conexao.prepareStatement("UPDATE manutencoes SET data_termino = ?, status = ? WHERE codigo = ? AND status = ?")) {
            statement.setString(1, dataTermino.toString());
            statement.setString(2, Manutencao.STATUS_CONCLUIDA);
            statement.setInt(3, codigo);
            statement.setString(4, Manutencao.STATUS_EM_ANDAMENTO);
            if (statement.executeUpdate() != 1) {
                throw new SQLException("A manutenção não está mais em andamento.");
            }
        }
    }

    private Manutencao mapear(Connection conexao, ResultSet resultado) throws SQLException {
        Bicicleta bicicleta = bicicletaDAO.buscarPorCodigo(conexao, resultado.getString("codigo_bicicleta"));
        Funcionario funcionario = funcionarioDAO.buscarPorMatricula(conexao, resultado.getString("matricula_funcionario"));
        String termino = resultado.getString("data_termino");
        return new Manutencao(resultado.getInt("codigo"), resultado.getString("motivo"),
                LocalDateTime.parse(resultado.getString("data_inicio")),
                LocalDateTime.parse(resultado.getString("data_previsao_liberacao")),
                termino == null ? null : LocalDateTime.parse(termino), bicicleta, funcionario, resultado.getString("status"));
    }
}
