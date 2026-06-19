package br.ufms.zycle.controller;

import br.ufms.zycle.model.Bicicleta;
import br.ufms.zycle.model.Cliente;
import br.ufms.zycle.model.Devolucao;
import br.ufms.zycle.model.Funcionario;
import br.ufms.zycle.model.Locacao;
import br.ufms.zycle.model.Manutencao;
import br.ufms.zycle.model.negocio.GerenciadoraBicicleta;
import br.ufms.zycle.model.negocio.GerenciadoraDevolucao;
import br.ufms.zycle.model.negocio.GerenciadoraLocacao;
import br.ufms.zycle.model.negocio.GerenciadoraLogin;
import br.ufms.zycle.model.negocio.GerenciadoraManutencao;
import br.ufms.zycle.view.LoginFrame;
import br.ufms.zycle.view.MainFrame;

import java.time.LocalDateTime;
import java.util.List;

public class ZycleController {
    private final GerenciadoraLogin gerenciadoraLogin = new GerenciadoraLogin();
    private final GerenciadoraLocacao gerenciadoraLocacao = new GerenciadoraLocacao();
    private final GerenciadoraDevolucao gerenciadoraDevolucao = new GerenciadoraDevolucao();
    private final GerenciadoraBicicleta gerenciadoraBicicleta = new GerenciadoraBicicleta();
    private final GerenciadoraManutencao gerenciadoraManutencao = new GerenciadoraManutencao();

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

    public void abrirBicicletas() {
        if (mainFrame != null) {
            mainFrame.exibirBicicletas();
        }
    }

    public void abrirManutencoes() {
        if (mainFrame != null) {
            mainFrame.exibirManutencoes();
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
        return gerenciadoraBicicleta.listarBicicletas();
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

    public Bicicleta cadastrarBicicleta(String codigo, String modelo, String marca, String categoria, double valorDiaria) {
        Bicicleta bicicleta = gerenciadoraBicicleta.cadastrarBicicleta(codigo, modelo, marca, categoria, valorDiaria);
        atualizarTelas();
        return bicicleta;
    }

    public void alterarBicicleta(String codigo, String modelo, String marca, String categoria, double valorDiaria) {
        gerenciadoraBicicleta.alterarBicicleta(codigo, modelo, marca, categoria, valorDiaria);
        atualizarTelas();
    }

    public void removerBicicleta(String codigo) {
        gerenciadoraBicicleta.removerBicicleta(codigo);
        atualizarTelas();
    }

    public Manutencao registrarManutencao(String codigoBicicleta, String motivo, LocalDateTime dataInicio,
                                          LocalDateTime previsaoLiberacao) {
        Manutencao manutencao = gerenciadoraManutencao.registrarManutencao(
                codigoBicicleta, motivo, dataInicio, previsaoLiberacao);
        atualizarTelas();
        return manutencao;
    }

    public void concluirManutencao(int codigoManutencao, LocalDateTime dataTermino) {
        gerenciadoraManutencao.concluirManutencao(codigoManutencao, dataTermino);
        atualizarTelas();
    }

    public List<Manutencao> listarManutencoes() {
        return gerenciadoraManutencao.listarManutencoes();
    }

    public List<Manutencao> listarManutencoesEmAndamento() {
        return gerenciadoraManutencao.listarManutencoesEmAndamento();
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
