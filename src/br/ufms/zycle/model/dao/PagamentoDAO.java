package br.ufms.zycle.model.dao;

import br.ufms.zycle.model.Pagamento;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.math.BigDecimal;

public class PagamentoDAO {
    void inserir(Connection conexao, int codigoLocacao, Pagamento pagamento) throws SQLException {
        try (PreparedStatement statement = conexao.prepareStatement("INSERT INTO pagamentos (codigo_locacao, forma, valor, aprovado) VALUES (?, ?, ?, ?)")) {
            statement.setInt(1, codigoLocacao);
            statement.setString(2, pagamento.getForma());
            statement.setBigDecimal(3, BigDecimal.valueOf(pagamento.getValor()));
            statement.setBoolean(4, pagamento.isAprovado());
            statement.executeUpdate();
        }
    }
}
