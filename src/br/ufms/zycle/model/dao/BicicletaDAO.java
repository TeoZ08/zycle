package br.ufms.zycle.model.dao;

import br.ufms.zycle.model.Bicicleta;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class BicicletaDAO {
    public void inserir(Bicicleta bicicleta) {
        try (Connection conexao = ConexaoBD.abrirConexao()) {
            inserir(conexao, bicicleta);
        } catch (SQLException e) {
            if (e.getMessage() != null && e.getMessage().toLowerCase().contains("unique")) {
                throw new IllegalArgumentException("Já existe bicicleta cadastrada com este código.", e);
            }
            throw new IllegalStateException("Não foi possível salvar a bicicleta.", e);
        }
    }

    void inserir(Connection conexao, Bicicleta bicicleta) throws SQLException {
        try (PreparedStatement statement = conexao.prepareStatement("INSERT INTO bicicletas (codigo, modelo, marca, categoria, valor_diaria, situacao) VALUES (?, ?, ?, ?, ?, ?)")) {
            statement.setString(1, bicicleta.getCodigo());
            statement.setString(2, bicicleta.getModelo());
            statement.setString(3, bicicleta.getMarca());
            statement.setString(4, bicicleta.getCategoria());
            statement.setBigDecimal(5, BigDecimal.valueOf(bicicleta.getValorDiaria()));
            statement.setString(6, bicicleta.getSituacao());
            statement.executeUpdate();
        }
    }

    public Bicicleta buscarPorCodigo(String codigo) {
        try (Connection conexao = ConexaoBD.abrirConexao()) {
            return buscarPorCodigo(conexao, codigo);
        } catch (SQLException e) {
            throw new IllegalStateException("Não foi possível consultar a bicicleta.", e);
        }
    }

    Bicicleta buscarPorCodigo(Connection conexao, String codigo) throws SQLException {
        try (PreparedStatement statement = conexao.prepareStatement("SELECT codigo, modelo, marca, categoria, valor_diaria, situacao FROM bicicletas WHERE upper(codigo) = upper(?)")) {
            statement.setString(1, codigo);
            try (ResultSet resultado = statement.executeQuery()) {
                return resultado.next() ? mapear(resultado) : null;
            }
        }
    }

    public List<Bicicleta> listar() {
        List<Bicicleta> bicicletas = new ArrayList<>();
        try (Connection conexao = ConexaoBD.abrirConexao();
             PreparedStatement statement = conexao.prepareStatement("SELECT codigo, modelo, marca, categoria, valor_diaria, situacao FROM bicicletas ORDER BY codigo");
             ResultSet resultado = statement.executeQuery()) {
            while (resultado.next()) {
                bicicletas.add(mapear(resultado));
            }
            return bicicletas;
        } catch (SQLException e) {
            throw new IllegalStateException("Não foi possível listar as bicicletas.", e);
        }
    }

    public List<Bicicleta> listarDisponiveis() {
        List<Bicicleta> bicicletas = new ArrayList<>();
        try (Connection conexao = ConexaoBD.abrirConexao();
             PreparedStatement statement = conexao.prepareStatement("SELECT codigo, modelo, marca, categoria, valor_diaria, situacao FROM bicicletas WHERE situacao = ? ORDER BY codigo")) {
            statement.setString(1, Bicicleta.SITUACAO_DISPONIVEL);
            try (ResultSet resultado = statement.executeQuery()) {
                while (resultado.next()) {
                    bicicletas.add(mapear(resultado));
                }
            }
            return bicicletas;
        } catch (SQLException e) {
            throw new IllegalStateException("Não foi possível listar as bicicletas disponíveis.", e);
        }
    }

    public void alterarDados(String codigo, String modelo, String marca, String categoria, double valorDiaria) {
        try (Connection conexao = ConexaoBD.abrirConexao();
             PreparedStatement statement = conexao.prepareStatement("UPDATE bicicletas SET modelo = ?, marca = ?, categoria = ?, valor_diaria = ? WHERE codigo = ?")) {
            statement.setString(1, modelo);
            statement.setString(2, marca);
            statement.setString(3, categoria);
            statement.setBigDecimal(4, BigDecimal.valueOf(valorDiaria));
            statement.setString(5, codigo);
            if (statement.executeUpdate() == 0) {
                throw new IllegalArgumentException("Bicicleta não encontrada.");
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Não foi possível alterar a bicicleta.", e);
        }
    }

    void atualizarSituacao(Connection conexao, String codigo, String situacao) throws SQLException {
        try (PreparedStatement statement = conexao.prepareStatement("UPDATE bicicletas SET situacao = ? WHERE codigo = ?")) {
            statement.setString(1, situacao);
            statement.setString(2, codigo);
            if (statement.executeUpdate() == 0) {
                throw new SQLException("Bicicleta não encontrada durante a atualização.");
            }
        }
    }

    void ocuparSeDisponivel(Connection conexao, String codigo) throws SQLException {
        try (PreparedStatement statement = conexao.prepareStatement("UPDATE bicicletas SET situacao = ? WHERE codigo = ? AND situacao = ?")) {
            statement.setString(1, Bicicleta.SITUACAO_LOCADA);
            statement.setString(2, codigo);
            statement.setString(3, Bicicleta.SITUACAO_DISPONIVEL);
            if (statement.executeUpdate() != 1) {
                throw new SQLException("A bicicleta não está mais disponível.");
            }
        }
    }

    void colocarEmManutencaoSeNaoLocada(Connection conexao, String codigo) throws SQLException {
        try (PreparedStatement statement = conexao.prepareStatement("UPDATE bicicletas SET situacao = ? WHERE codigo = ? AND situacao <> ?")) {
            statement.setString(1, Bicicleta.SITUACAO_EM_MANUTENCAO);
            statement.setString(2, codigo);
            statement.setString(3, Bicicleta.SITUACAO_LOCADA);
            if (statement.executeUpdate() != 1) {
                throw new SQLException("A bicicleta não pode entrar em manutenção enquanto estiver locada.");
            }
        }
    }

    public void remover(String codigo) {
        try (Connection conexao = ConexaoBD.abrirConexao();
             PreparedStatement statement = conexao.prepareStatement("DELETE FROM bicicletas WHERE codigo = ?")) {
            statement.setString(1, codigo);
            if (statement.executeUpdate() == 0) {
                throw new IllegalArgumentException("Bicicleta não encontrada.");
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Não foi possível remover a bicicleta com histórico.", e);
        }
    }

    public boolean possuiHistorico(String codigo) {
        String sql = "SELECT EXISTS(SELECT 1 FROM locacoes WHERE codigo_bicicleta = ?) "
                + "OR EXISTS(SELECT 1 FROM manutencoes WHERE codigo_bicicleta = ?)";
        try (Connection conexao = ConexaoBD.abrirConexao();
             PreparedStatement statement = conexao.prepareStatement(sql)) {
            statement.setString(1, codigo);
            statement.setString(2, codigo);
            try (ResultSet resultado = statement.executeQuery()) {
                return resultado.next() && resultado.getInt(1) != 0;
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Não foi possível verificar o histórico da bicicleta.", e);
        }
    }

    private Bicicleta mapear(ResultSet resultado) throws SQLException {
        return new Bicicleta(resultado.getString("codigo"), resultado.getString("modelo"), resultado.getString("marca"),
                resultado.getString("categoria"), resultado.getBigDecimal("valor_diaria").doubleValue(), resultado.getString("situacao"));
    }
}
