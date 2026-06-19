package br.ufms.zycle.model.dao;

import br.ufms.zycle.model.Bicicleta;
import br.ufms.zycle.model.Cliente;
import br.ufms.zycle.model.Funcionario;
import br.ufms.zycle.model.Locacao;
import br.ufms.zycle.model.Pagamento;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class LocacaoDAO {
    private static final String CONSULTA_BASE = "SELECT l.codigo AS l_codigo, l.data_hora_inicio, l.data_hora_previsao_termino, l.valor_total, l.status, "
            + "c.cpf AS c_cpf, c.nome AS c_nome, c.endereco AS c_endereco, c.telefone AS c_telefone, c.email AS c_email, "
            + "b.codigo AS b_codigo, b.modelo AS b_modelo, b.marca AS b_marca, b.categoria AS b_categoria, b.valor_diaria AS b_valor_diaria, b.situacao AS b_situacao, "
            + "f.matricula AS f_matricula, f.cpf AS f_cpf, f.nome AS f_nome, f.endereco AS f_endereco, f.telefone AS f_telefone, f.email AS f_email, f.data_contratacao AS f_data_contratacao, f.tipo_permissao AS f_tipo_permissao, f.login AS f_login, "
            + "p.codigo AS p_codigo, p.forma AS p_forma, p.valor AS p_valor, p.aprovado AS p_aprovado "
            + "FROM locacoes l JOIN clientes c ON c.cpf = l.cpf_cliente "
            + "JOIN bicicletas b ON b.codigo = l.codigo_bicicleta "
            + "JOIN funcionarios f ON f.matricula = l.matricula_funcionario "
            + "LEFT JOIN pagamentos p ON p.codigo_locacao = l.codigo ";

    int inserir(Connection conexao, Locacao locacao) throws SQLException {
        try (PreparedStatement statement = conexao.prepareStatement("INSERT INTO locacoes "
                + "(cpf_cliente, codigo_bicicleta, matricula_funcionario, data_hora_inicio, data_hora_previsao_termino, valor_total, status) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?)", Statement.RETURN_GENERATED_KEYS)) {
            statement.setString(1, locacao.getCliente().getCpf());
            statement.setString(2, locacao.getBicicleta().getCodigo());
            statement.setString(3, locacao.getFuncionario().getMatricula());
            statement.setString(4, locacao.getDataHoraInicio().toString());
            statement.setString(5, locacao.getDataHoraPrevisaoTermino().toString());
            statement.setBigDecimal(6, BigDecimal.valueOf(locacao.getValorTotal()));
            statement.setString(7, locacao.getStatusPersistido());
            statement.executeUpdate();
            try (ResultSet chaves = statement.getGeneratedKeys()) {
                if (chaves.next()) {
                    return chaves.getInt(1);
                }
            }
        }
        throw new SQLException("Não foi possível obter o código da locação.");
    }

    public Locacao buscarPorCodigo(int codigo) {
        try (Connection conexao = ConexaoBD.abrirConexao()) {
            return buscarPorCodigo(conexao, codigo);
        } catch (SQLException e) {
            throw new IllegalStateException("Não foi possível consultar a locação.", e);
        }
    }

    Locacao buscarPorCodigo(Connection conexao, int codigo) throws SQLException {
        try (PreparedStatement statement = conexao.prepareStatement(CONSULTA_BASE + "WHERE l.codigo = ?")) {
            statement.setInt(1, codigo);
            try (ResultSet resultado = statement.executeQuery()) {
                return resultado.next() ? mapear(resultado) : null;
            }
        }
    }

    public List<Locacao> listar() {
        try (Connection conexao = ConexaoBD.abrirConexao()) {
            return listar(conexao, false);
        } catch (SQLException e) {
            throw new IllegalStateException("Não foi possível listar as locações.", e);
        }
    }

    public List<Locacao> listarEmAndamento() {
        try (Connection conexao = ConexaoBD.abrirConexao()) {
            return listar(conexao, true);
        } catch (SQLException e) {
            throw new IllegalStateException("Não foi possível listar as locações em andamento.", e);
        }
    }

    private List<Locacao> listar(Connection conexao, boolean apenasEmAndamento) throws SQLException {
        String sql = CONSULTA_BASE + (apenasEmAndamento ? "WHERE l.status = ? " : "") + "ORDER BY l.codigo DESC";
        List<Locacao> locacoes = new ArrayList<>();
        try (PreparedStatement statement = conexao.prepareStatement(sql)) {
            if (apenasEmAndamento) {
                statement.setString(1, Locacao.STATUS_EM_ANDAMENTO);
            }
            try (ResultSet resultado = statement.executeQuery()) {
                while (resultado.next()) {
                    locacoes.add(mapear(resultado));
                }
            }
        }
        return locacoes;
    }

    void encerrar(Connection conexao, int codigo) throws SQLException {
        try (PreparedStatement statement = conexao.prepareStatement("UPDATE locacoes SET status = ? WHERE codigo = ? AND status = ?")) {
            statement.setString(1, Locacao.STATUS_ENCERRADA);
            statement.setInt(2, codigo);
            statement.setString(3, Locacao.STATUS_EM_ANDAMENTO);
            if (statement.executeUpdate() != 1) {
                throw new SQLException("A locação não está mais em andamento.");
            }
        }
    }

    private Locacao mapear(ResultSet resultado) throws SQLException {
        Cliente cliente = new Cliente(resultado.getString("c_cpf"), resultado.getString("c_nome"),
                resultado.getString("c_endereco"), resultado.getString("c_telefone"), resultado.getString("c_email"));
        Bicicleta bicicleta = new Bicicleta(resultado.getString("b_codigo"), resultado.getString("b_modelo"),
                resultado.getString("b_marca"), resultado.getString("b_categoria"),
                resultado.getBigDecimal("b_valor_diaria").doubleValue(), resultado.getString("b_situacao"));
        Funcionario funcionario = new Funcionario(resultado.getString("f_matricula"), resultado.getString("f_cpf"),
                resultado.getString("f_nome"), resultado.getString("f_endereco"), resultado.getString("f_telefone"),
                resultado.getString("f_email"), resultado.getString("f_data_contratacao"),
                resultado.getString("f_tipo_permissao"), resultado.getString("f_login"));
        Pagamento pagamento = resultado.getObject("p_codigo") == null ? null
                : new Pagamento(resultado.getInt("p_codigo"), resultado.getString("p_forma"),
                resultado.getBigDecimal("p_valor").doubleValue(), resultado.getBoolean("p_aprovado"));
        return new Locacao(resultado.getInt("l_codigo"), LocalDateTime.parse(resultado.getString("data_hora_inicio")),
                LocalDateTime.parse(resultado.getString("data_hora_previsao_termino")), resultado.getBigDecimal("valor_total").doubleValue(),
                resultado.getString("status"), cliente, bicicleta, funcionario, pagamento);
    }
}
