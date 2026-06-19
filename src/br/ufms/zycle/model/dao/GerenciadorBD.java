package br.ufms.zycle.model.dao;

import br.ufms.zycle.model.Bicicleta;
import br.ufms.zycle.model.Cliente;
import br.ufms.zycle.model.Devolucao;
import br.ufms.zycle.model.Funcionario;
import br.ufms.zycle.model.Locacao;
import br.ufms.zycle.model.Manutencao;
import br.ufms.zycle.model.Pagamento;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

/**
 * Fachada de persistência e sessão. A fonte oficial dos dados são os DAOs
 * SQLite; esta classe não mantém coleções em memória.
 */
public class GerenciadorBD {
    private static final GerenciadorBD INSTANCIA = new GerenciadorBD();

    private final FuncionarioDAO funcionarioDAO = new FuncionarioDAO();
    private final ClienteDAO clienteDAO = new ClienteDAO();
    private final BicicletaDAO bicicletaDAO = new BicicletaDAO();
    private final LocacaoDAO locacaoDAO = new LocacaoDAO();
    private final PagamentoDAO pagamentoDAO = new PagamentoDAO();
    private final DevolucaoDAO devolucaoDAO = new DevolucaoDAO();
    private final ManutencaoDAO manutencaoDAO = new ManutencaoDAO();

    private Funcionario funcionarioAutenticado;

    private GerenciadorBD() {
        ConexaoBD.inicializar();
    }

    public static GerenciadorBD getInstancia() {
        return INSTANCIA;
    }

    public Funcionario autenticar(String login, String senha) {
        Funcionario funcionario = funcionarioDAO.autenticar(login, senha);
        if (funcionario != null) {
            funcionarioAutenticado = funcionario;
        }
        return funcionario;
    }

    public Funcionario obterFuncionarioAutenticado() {
        return funcionarioAutenticado;
    }

    public void encerrarSessao() {
        funcionarioAutenticado = null;
    }

    public Cliente obterCliente(String cpf) {
        return clienteDAO.buscarPorCpf(cpf);
    }

    public void salvarCliente(Cliente cliente) {
        clienteDAO.salvar(cliente);
    }

    public List<Cliente> listarClientes() {
        return clienteDAO.listar();
    }

    public Bicicleta obterBicicleta(String codigo) {
        return bicicletaDAO.buscarPorCodigo(codigo);
    }

    public List<Bicicleta> listarBicicletas() {
        return bicicletaDAO.listar();
    }

    public List<Bicicleta> listarBicicletasDisponiveis() {
        return bicicletaDAO.listarDisponiveis();
    }

    public void salvarBicicleta(Bicicleta bicicleta) {
        bicicletaDAO.inserir(bicicleta);
    }

    public void alterarBicicleta(String codigo, String modelo, String marca, String categoria, double valorDiaria) {
        bicicletaDAO.alterarDados(codigo, modelo, marca, categoria, valorDiaria);
    }

    public void removerBicicleta(String codigo) {
        bicicletaDAO.remover(codigo);
    }

    public boolean bicicletaPossuiHistorico(String codigo) {
        return bicicletaDAO.possuiHistorico(codigo);
    }

    public Locacao obterLocacao(int codigo) {
        return locacaoDAO.buscarPorCodigo(codigo);
    }

    public List<Locacao> listarLocacoes() {
        return locacaoDAO.listar();
    }

    public List<Locacao> listarLocacoesEmAndamento() {
        return locacaoDAO.listarEmAndamento();
    }

    public List<Devolucao> listarDevolucoes() {
        return devolucaoDAO.listar();
    }

    public List<Manutencao> listarManutencoes() {
        return manutencaoDAO.listar();
    }

    public List<Manutencao> listarManutencoesEmAndamento() {
        return manutencaoDAO.listarEmAndamento();
    }

    public Manutencao obterManutencao(int codigo) {
        return manutencaoDAO.buscarPorCodigo(codigo);
    }

    public boolean existeManutencaoEmAndamento(String codigoBicicleta) {
        return manutencaoDAO.existeEmAndamentoParaBicicleta(codigoBicicleta);
    }

    public Locacao registrarLocacaoAtomica(Locacao locacao, Pagamento pagamento) {
        return emTransacao(conexao -> {
            int codigo = locacaoDAO.inserir(conexao, locacao);
            pagamentoDAO.inserir(conexao, codigo, pagamento);
            bicicletaDAO.ocuparSeDisponivel(conexao, locacao.getBicicleta().getCodigo());
            return locacaoDAO.buscarPorCodigo(conexao, codigo);
        }, "Não foi possível registrar a locação.");
    }

    public Devolucao registrarDevolucaoAtomica(Devolucao devolucao, String novaSituacao) {
        return emTransacao(conexao -> {
            int codigo = devolucaoDAO.inserir(conexao, devolucao);
            locacaoDAO.encerrar(conexao, devolucao.getLocacao().getCodigo());
            bicicletaDAO.atualizarSituacao(conexao, devolucao.getLocacao().getBicicleta().getCodigo(), novaSituacao);
            return devolucaoDAO.buscarPorCodigo(conexao, codigo);
        }, "Não foi possível registrar a devolução.");
    }

    public Manutencao registrarManutencaoAtomica(Manutencao manutencao) {
        return emTransacao(conexao -> {
            int codigo = manutencaoDAO.inserir(conexao, manutencao);
            bicicletaDAO.colocarEmManutencaoSeNaoLocada(conexao, manutencao.getBicicleta().getCodigo());
            return manutencaoDAO.buscarPorCodigo(conexao, codigo);
        }, "Não foi possível registrar a manutenção.");
    }

    public void concluirManutencaoAtomica(Manutencao manutencao) {
        emTransacao(conexao -> {
            manutencaoDAO.concluir(conexao, manutencao.getCodigo(), manutencao.getDataTermino());
            bicicletaDAO.atualizarSituacao(conexao, manutencao.getBicicleta().getCodigo(), Bicicleta.SITUACAO_DISPONIVEL);
            return null;
        }, "Não foi possível concluir a manutenção.");
    }

    private <T> T emTransacao(OperacaoTransacional<T> operacao, String mensagemErro) {
        try (Connection conexao = ConexaoBD.abrirConexao()) {
            conexao.setAutoCommit(false);
            try {
                T resultado = operacao.executar(conexao);
                conexao.commit();
                return resultado;
            } catch (Exception e) {
                try {
                    conexao.rollback();
                } catch (SQLException rollbackErro) {
                    e.addSuppressed(rollbackErro);
                }
                if (e instanceof IllegalArgumentException excecaoRegra) {
                    throw excecaoRegra;
                }
                throw new IllegalStateException(mensagemErro, e);
            } finally {
                try {
                    conexao.setAutoCommit(true);
                } catch (SQLException ignored) {
                    // A conexão será fechada logo em seguida.
                }
            }
        } catch (SQLException e) {
            throw new IllegalStateException(mensagemErro, e);
        }
    }

    @FunctionalInterface
    private interface OperacaoTransacional<T> {
        T executar(Connection conexao) throws Exception;
    }
}
