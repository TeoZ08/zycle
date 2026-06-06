package br.ufms.zycle.controller;

import br.ufms.zycle.dao.GerenciadorBD;
import br.ufms.zycle.model.*;

import java.time.LocalDateTime;
import java.util.List;

public class ControladoraLocacao {
    private final GerenciadorBD gerenciadorBD = GerenciadorBD.getInstancia();

    public Locacao registrarLocacao(String cpfCliente, String codigoBicicleta, LocalDateTime dataHoraInicio,
                                    LocalDateTime dataHoraPrevisaoTermino, double valorTotal, String formaPagamento) {
        Cliente cli = gerenciadorBD.obterCliente(cpfCliente);
        Bicicleta bike = gerenciadorBD.obterBicicleta(codigoBicicleta);
        Funcionario func = gerenciadorBD.obterFuncionarioAutenticado();

        if (func == null) {
            throw new IllegalStateException("Nenhum funcionário autenticado.");
        }
        if (cli == null) {
            throw new IllegalArgumentException("Cliente não encontrado.");
        }
        if (bike == null) {
            throw new IllegalArgumentException("Bicicleta não encontrada.");
        }
        if (!bike.estaDisponivel()) {
            throw new IllegalArgumentException("A bicicleta selecionada não está disponível.");
        }
        if (!dataHoraPrevisaoTermino.isAfter(dataHoraInicio)) {
            throw new IllegalArgumentException("A previsão de término deve ser posterior ao início.");
        }

        Locacao loc = new Locacao(dataHoraInicio, dataHoraPrevisaoTermino, valorTotal);
        loc.associarCliente(cli);
        loc.associarBicicleta(bike);
        loc.associarFuncionario(func);
        Pagamento pag = loc.finalizarLocacao(formaPagamento);

        gerenciadorBD.salvarLocacao(loc);
        gerenciadorBD.salvarPagamento(pag);
        return loc;
    }

    public double calcularValorTotal(String codigoBicicleta, LocalDateTime dataHoraInicio, LocalDateTime dataHoraPrevisaoTermino) {
        Bicicleta bike = gerenciadorBD.obterBicicleta(codigoBicicleta);
        if (bike == null) {
            throw new IllegalArgumentException("Bicicleta não encontrada.");
        }
        if (!dataHoraPrevisaoTermino.isAfter(dataHoraInicio)) {
            throw new IllegalArgumentException("A previsão de término deve ser posterior ao início.");
        }
        return Locacao.calcularValorTotal(bike, dataHoraInicio, dataHoraPrevisaoTermino);
    }

    public List<Cliente> listarClientes() { return gerenciadorBD.listarClientes(); }
    public List<Bicicleta> listarBicicletasDisponiveis() { return gerenciadorBD.listarBicicletasDisponiveis(); }
    public List<Locacao> listarLocacoes() { return gerenciadorBD.listarLocacoes(); }
}
