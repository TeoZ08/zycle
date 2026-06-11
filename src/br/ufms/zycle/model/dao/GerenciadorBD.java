package br.ufms.zycle.model.dao;

import br.ufms.zycle.model.*;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class GerenciadorBD {
    private static final GerenciadorBD INSTANCIA = new GerenciadorBD();

    private final List<Cliente> clientes = new ArrayList<>();
    private final List<Bicicleta> bicicletas = new ArrayList<>();
    private final List<Funcionario> funcionarios = new ArrayList<>();
    private final List<Locacao> locacoes = new ArrayList<>();
    private final List<Pagamento> pagamentos = new ArrayList<>();
    private final List<Devolucao> devolucoes = new ArrayList<>();

    private Funcionario funcionarioAutenticado;

    private GerenciadorBD() {
        carregarDadosIniciais();
    }

    public static GerenciadorBD getInstancia() {
        return INSTANCIA;
    }

    private void carregarDadosIniciais() {
        // A base de clientes começa vazia. O cadastro é feito pelo usuário durante o uso do sistema.

        bicicletas.add(new Bicicleta("B001", "Urbana Aro 29", "Caloi", "adulto", 40.0, "disponivel"));
        bicicletas.add(new Bicicleta("B002", "Passeio Aro 26", "Sense", "adulto", 35.0, "disponivel"));
        bicicletas.add(new Bicicleta("B003", "Infantil Aro 20", "Caloi", "infantil", 25.0, "disponivel"));
        bicicletas.add(new Bicicleta("B004", "Urbana Aro 29 Plus", "Oggi", "adulto", 45.0, "em manutenção"));

        funcionarios.add(new Funcionario("F001", "00000000000", "Administrador do Sistema", "Sede Zycle", "67000000000", "admin@zycle.com", "01/01/2026", "administrador", "admin", "123"));
        funcionarios.add(new Funcionario("F002", "11111111111", "Funcionario Zycle", "Sede Zycle", "67000000001", "funcionario@zycle.com", "10/01/2026", "funcionario", "func", "123"));
    }

    public Funcionario autenticar(String login, String senha) {
        for (Funcionario funcionario : funcionarios) {
            if (funcionario.getLogin().equalsIgnoreCase(login) && funcionario.getSenha().equals(senha)) {
                funcionarioAutenticado = funcionario;
                return funcionario;
            }
        }
        return null;
    }

    public Funcionario obterFuncionarioAutenticado() {
        return funcionarioAutenticado;
    }

    public void encerrarSessao() {
        funcionarioAutenticado = null;
    }

    public Cliente obterCliente(String cpfCliente) {
        for (Cliente cliente : clientes) {
            if (cliente.getCpf().equals(cpfCliente)) {
                return cliente;
            }
        }
        return null;
    }


    public void salvarCliente(Cliente cliente) {
        if (cliente == null) {
            throw new IllegalArgumentException("Cliente inválido.");
        }
        if (obterCliente(cliente.getCpf()) != null) {
            throw new IllegalArgumentException("Já existe cliente cadastrado com este CPF.");
        }
        clientes.add(cliente);
    }

    public Bicicleta obterBicicleta(String codigoBicicleta) {
        for (Bicicleta bicicleta : bicicletas) {
            if (bicicleta.getCodigo().equalsIgnoreCase(codigoBicicleta)) {
                return bicicleta;
            }
        }
        return null;
    }

    public Locacao obterLocacao(int codigoLocacao) {
        for (Locacao locacao : locacoes) {
            if (locacao.getCodigo() == codigoLocacao) {
                return locacao;
            }
        }
        return null;
    }

    public void salvarLocacao(Locacao locacao) {
        if (!locacoes.contains(locacao)) {
            locacoes.add(locacao);
        }
    }

    public void salvarPagamento(Pagamento pagamento) {
        if (!pagamentos.contains(pagamento)) {
            pagamentos.add(pagamento);
        }
    }

    public void salvarDevolucao(Devolucao devolucao) {
        if (!devolucoes.contains(devolucao)) {
            devolucoes.add(devolucao);
        }
    }

    public List<Cliente> listarClientes() { return Collections.unmodifiableList(clientes); }
    public List<Bicicleta> listarBicicletas() { return Collections.unmodifiableList(bicicletas); }
    public List<Funcionario> listarFuncionarios() { return Collections.unmodifiableList(funcionarios); }
    public List<Locacao> listarLocacoes() { return Collections.unmodifiableList(locacoes); }
    public List<Devolucao> listarDevolucoes() { return Collections.unmodifiableList(devolucoes); }

    public List<Bicicleta> listarBicicletasDisponiveis() {
        List<Bicicleta> disponiveis = new ArrayList<>();
        for (Bicicleta bicicleta : bicicletas) {
            if (bicicleta.estaDisponivel()) {
                disponiveis.add(bicicleta);
            }
        }
        return disponiveis;
    }

    public List<Locacao> listarLocacoesEmAndamento() {
        List<Locacao> emAndamento = new ArrayList<>();
        for (Locacao locacao : locacoes) {
            if ("Em andamento".equalsIgnoreCase(locacao.getStatus())) {
                emAndamento.add(locacao);
            }
        }
        return emAndamento;
    }
}
