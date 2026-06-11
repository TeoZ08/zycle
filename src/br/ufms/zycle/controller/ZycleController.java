package br.ufms.zycle.controller;

import br.ufms.zycle.model.Bicicleta;
import br.ufms.zycle.model.Cliente;
import br.ufms.zycle.model.Devolucao;
import br.ufms.zycle.model.Funcionario;
import br.ufms.zycle.model.Locacao;
import br.ufms.zycle.model.negocio.GerenciadoraDevolucao;
import br.ufms.zycle.model.negocio.GerenciadoraLocacao;
import br.ufms.zycle.model.negocio.GerenciadoraLogin;
import br.ufms.zycle.view.LoginFrame;
import br.ufms.zycle.view.MainFrame;

import java.time.LocalDateTime;
import java.util.List;

public class ZycleController {
    private final GerenciadoraLogin gerenciadoraLogin = new GerenciadoraLogin();
    private final GerenciadoraLocacao gerenciadoraLocacao = new GerenciadoraLocacao();
    private final GerenciadoraDevolucao gerenciadoraDevolucao = new GerenciadoraDevolucao();

    private LoginFrame loginFrame;
    private MainFrame mainFrame;

    public void iniciar() {
        abrirLogin();
    }

    public void autenticar(String login, String senha) {
        Funcionario funcionario = gerenciadoraLogin.autenticar(login, senha);
        if (loginFrame != null) {
            loginFrame.fechar();
            loginFrame = null;
        }
        mainFrame = new MainFrame(this, funcionario);
        mainFrame.setVisible(true);
    }

    public void abrirResumo() {
        if (mainFrame != null) {
            mainFrame.exibirResumo();
        }
    }

    public void abrirCliente() {
        if (mainFrame != null) {
            mainFrame.exibirCliente();
        }
    }

    public void abrirLocacao() {
        if (mainFrame != null) {
            mainFrame.exibirLocacao();
        }
    }

    public void abrirDevolucao() {
        if (mainFrame != null) {
            mainFrame.exibirDevolucao();
        }
    }

    public void trocarUsuario() {
        gerenciadoraLogin.encerrarSessao();
        if (mainFrame != null) {
            mainFrame.fechar();
            mainFrame = null;
        }
        abrirLogin();
    }

    public void cadastrarCliente(String cpf, String nome, String endereco, String telefone, String email) {
        gerenciadoraLocacao.cadastrarCliente(cpf, nome, endereco, telefone, email);
        atualizarTelas();
    }

    public List<Cliente> listarClientes() {
        return gerenciadoraLocacao.listarClientes();
    }

    public List<Bicicleta> listarBicicletas() {
        return gerenciadoraLocacao.listarBicicletas();
    }

    public List<Bicicleta> listarBicicletasDisponiveis() {
        return gerenciadoraLocacao.listarBicicletasDisponiveis();
    }

    public List<Locacao> listarLocacoes() {
        return gerenciadoraLocacao.listarLocacoes();
    }

    public List<Locacao> listarLocacoesEmAndamento() {
        return gerenciadoraDevolucao.listarLocacoesEmAndamento();
    }

    public List<Devolucao> listarDevolucoes() {
        return gerenciadoraDevolucao.listarDevolucoes();
    }

    public double calcularValorTotal(String codigoBicicleta, LocalDateTime inicio, LocalDateTime previsaoTermino) {
        return gerenciadoraLocacao.calcularValorTotal(codigoBicicleta, inicio, previsaoTermino);
    }

    public Locacao registrarLocacao(String cpfCliente, String codigoBicicleta, LocalDateTime inicio,
                                    LocalDateTime previsaoTermino, double valorTotal, String formaPagamento) {
        Locacao locacao = gerenciadoraLocacao.registrarLocacao(
                cpfCliente, codigoBicicleta, inicio, previsaoTermino, valorTotal, formaPagamento);
        atualizarTelas();
        return locacao;
    }

    public Devolucao registrarDevolucao(int codigoLocacao, LocalDateTime dataDevolucao, String situacaoBicicleta) {
        Devolucao devolucao = gerenciadoraDevolucao.registrarDevolucao(codigoLocacao, dataDevolucao, situacaoBicicleta);
        atualizarTelas();
        return devolucao;
    }

    private void abrirLogin() {
        loginFrame = new LoginFrame(this);
        loginFrame.setVisible(true);
    }

    private void atualizarTelas() {
        if (mainFrame != null) {
            mainFrame.atualizarTelas();
        }
    }
}
