package br.ufms.zycle.model.dao;

import br.ufms.zycle.model.Bicicleta;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.math.BigDecimal;

final class InicializadorBD {
    private InicializadorBD() {
    }

    static void criarEstruturaEPopular(Connection conexao) throws SQLException {
        try (Statement statement = conexao.createStatement()) {
            statement.execute("CREATE TABLE IF NOT EXISTS funcionarios ("
                    + "matricula TEXT PRIMARY KEY, cpf TEXT NOT NULL UNIQUE, nome TEXT NOT NULL, endereco TEXT, "
                    + "telefone TEXT, email TEXT, data_contratacao TEXT NOT NULL, tipo_permissao TEXT NOT NULL, "
                    + "login TEXT NOT NULL UNIQUE, senha_hash TEXT NOT NULL, senha_salt TEXT NOT NULL)");
            statement.execute("CREATE TABLE IF NOT EXISTS clientes ("
                    + "cpf TEXT PRIMARY KEY, nome TEXT NOT NULL, endereco TEXT, telefone TEXT, email TEXT)");
            statement.execute("CREATE TABLE IF NOT EXISTS bicicletas ("
                    + "codigo TEXT PRIMARY KEY, modelo TEXT NOT NULL, marca TEXT NOT NULL, categoria TEXT NOT NULL, "
                    + "valor_diaria NUMERIC NOT NULL CHECK(valor_diaria > 0), situacao TEXT NOT NULL "
                    + "CHECK(situacao IN ('disponivel', 'locada', 'em_manutencao')))");
            statement.execute("CREATE TABLE IF NOT EXISTS locacoes ("
                    + "codigo INTEGER PRIMARY KEY AUTOINCREMENT, cpf_cliente TEXT NOT NULL, codigo_bicicleta TEXT NOT NULL, "
                    + "matricula_funcionario TEXT NOT NULL, data_hora_inicio TEXT NOT NULL, "
                    + "data_hora_previsao_termino TEXT NOT NULL, valor_total NUMERIC NOT NULL, status TEXT NOT NULL "
                    + "CHECK(status IN ('em_andamento', 'encerrada')), "
                    + "FOREIGN KEY(cpf_cliente) REFERENCES clientes(cpf), "
                    + "FOREIGN KEY(codigo_bicicleta) REFERENCES bicicletas(codigo), "
                    + "FOREIGN KEY(matricula_funcionario) REFERENCES funcionarios(matricula))");
            statement.execute("CREATE TABLE IF NOT EXISTS pagamentos ("
                    + "codigo INTEGER PRIMARY KEY AUTOINCREMENT, codigo_locacao INTEGER NOT NULL UNIQUE, forma TEXT NOT NULL, "
                    + "valor NUMERIC NOT NULL, aprovado INTEGER NOT NULL, "
                    + "FOREIGN KEY(codigo_locacao) REFERENCES locacoes(codigo))");
            statement.execute("CREATE TABLE IF NOT EXISTS devolucoes ("
                    + "codigo INTEGER PRIMARY KEY AUTOINCREMENT, codigo_locacao INTEGER NOT NULL UNIQUE, "
                    + "data_devolucao TEXT NOT NULL, situacao_bicicleta TEXT NOT NULL, matricula_funcionario TEXT NOT NULL, "
                    + "FOREIGN KEY(codigo_locacao) REFERENCES locacoes(codigo), "
                    + "FOREIGN KEY(matricula_funcionario) REFERENCES funcionarios(matricula))");
            statement.execute("CREATE TABLE IF NOT EXISTS manutencoes ("
                    + "codigo INTEGER PRIMARY KEY AUTOINCREMENT, codigo_bicicleta TEXT NOT NULL, motivo TEXT NOT NULL, "
                    + "data_inicio TEXT NOT NULL, data_previsao_liberacao TEXT NOT NULL, data_termino TEXT, "
                    + "matricula_funcionario TEXT NOT NULL, status TEXT NOT NULL CHECK(status IN ('em_andamento', 'concluida')), "
                    + "FOREIGN KEY(codigo_bicicleta) REFERENCES bicicletas(codigo), "
                    + "FOREIGN KEY(matricula_funcionario) REFERENCES funcionarios(matricula))");
            statement.execute("CREATE UNIQUE INDEX IF NOT EXISTS idx_manutencao_ativa_por_bicicleta "
                    + "ON manutencoes(codigo_bicicleta) WHERE status = 'em_andamento'");
        }
        popularFuncionariosSeVazio(conexao);
        popularBicicletasSeVazio(conexao);
        popularManutencoesSeVazio(conexao);
    }

    private static void popularFuncionariosSeVazio(Connection conexao) throws SQLException {
        if (!funcionariosVazios(conexao)) {
            return;
        }
        inserirFuncionario(conexao, "F001", "00000000000", "Administrador do Sistema", "Sede Zycle",
                "67000000000", "admin@zycle.com", "2026-01-01", "administrador", "admin", "123");
        inserirFuncionario(conexao, "F002", "11111111111", "Funcionario Zycle", "Sede Zycle",
                "67000000001", "funcionario@zycle.com", "2026-01-10", "funcionario", "func", "123");
    }

    private static void popularBicicletasSeVazio(Connection conexao) throws SQLException {
        if (!bicicletasVazias(conexao)) {
            return;
        }
        inserirBicicleta(conexao, "B001", "Urbana Aro 29", "Caloi", "adulto", 40.0, Bicicleta.SITUACAO_DISPONIVEL);
        inserirBicicleta(conexao, "B002", "Passeio Aro 26", "Sense", "adulto", 35.0, Bicicleta.SITUACAO_DISPONIVEL);
        inserirBicicleta(conexao, "B003", "Infantil Aro 20", "Caloi", "infantil", 25.0, Bicicleta.SITUACAO_DISPONIVEL);
        inserirBicicleta(conexao, "B004", "Urbana Aro 29 Plus", "Oggi", "adulto", 45.0, Bicicleta.SITUACAO_EM_MANUTENCAO);
    }

    private static void popularManutencoesSeVazio(Connection conexao) throws SQLException {
        if (!manutencoesVazias(conexao)) {
            return;
        }
        // B004 nasce "em manutenção"; registramos a manutenção em andamento para que apareça na tabela.
        inserirManutencaoEmAndamento(conexao, "B004", "Revisão de freios e troca de pastilhas", "F002",
                "2026-06-20T09:00", "2026-06-22T09:00");
    }

    private static void inserirManutencaoEmAndamento(Connection conexao, String codigoBicicleta, String motivo,
                                                     String matriculaFuncionario, String dataInicio,
                                                     String dataPrevisaoLiberacao) throws SQLException {
        try (PreparedStatement statement = conexao.prepareStatement("INSERT INTO manutencoes "
                + "(codigo_bicicleta, motivo, data_inicio, data_previsao_liberacao, data_termino, matricula_funcionario, status) "
                + "VALUES (?, ?, ?, ?, NULL, ?, 'em_andamento')")) {
            statement.setString(1, codigoBicicleta);
            statement.setString(2, motivo);
            statement.setString(3, dataInicio);
            statement.setString(4, dataPrevisaoLiberacao);
            statement.setString(5, matriculaFuncionario);
            statement.executeUpdate();
        }
    }

    private static boolean manutencoesVazias(Connection conexao) throws SQLException {
        return tabelaVazia(conexao, "SELECT COUNT(*) FROM manutencoes");
    }

    private static boolean funcionariosVazios(Connection conexao) throws SQLException {
        return tabelaVazia(conexao, "SELECT COUNT(*) FROM funcionarios");
    }

    private static boolean bicicletasVazias(Connection conexao) throws SQLException {
        return tabelaVazia(conexao, "SELECT COUNT(*) FROM bicicletas");
    }

    private static boolean tabelaVazia(Connection conexao, String sql) throws SQLException {
        try (PreparedStatement statement = conexao.prepareStatement(sql);
             ResultSet resultado = statement.executeQuery()) {
            return resultado.next() && resultado.getInt(1) == 0;
        }
    }

    private static void inserirFuncionario(Connection conexao, String matricula, String cpf, String nome, String endereco,
                                            String telefone, String email, String contratacao, String permissao,
                                            String login, String senha) throws SQLException {
        String[] registroSenha = SenhaSegura.gerar(senha);
        try (PreparedStatement statement = conexao.prepareStatement("INSERT INTO funcionarios "
                + "(matricula, cpf, nome, endereco, telefone, email, data_contratacao, tipo_permissao, login, senha_hash, senha_salt) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)")) {
            statement.setString(1, matricula);
            statement.setString(2, cpf);
            statement.setString(3, nome);
            statement.setString(4, endereco);
            statement.setString(5, telefone);
            statement.setString(6, email);
            statement.setString(7, contratacao);
            statement.setString(8, permissao);
            statement.setString(9, login);
            statement.setString(10, registroSenha[0]);
            statement.setString(11, registroSenha[1]);
            statement.executeUpdate();
        }
    }

    private static void inserirBicicleta(Connection conexao, String codigo, String modelo, String marca,
                                         String categoria, double diaria, String situacao) throws SQLException {
        try (PreparedStatement statement = conexao.prepareStatement("INSERT INTO bicicletas "
                + "(codigo, modelo, marca, categoria, valor_diaria, situacao) VALUES (?, ?, ?, ?, ?, ?)")) {
            statement.setString(1, codigo);
            statement.setString(2, modelo);
            statement.setString(3, marca);
            statement.setString(4, categoria);
            statement.setBigDecimal(5, BigDecimal.valueOf(diaria));
            statement.setString(6, situacao);
            statement.executeUpdate();
        }
    }
}
