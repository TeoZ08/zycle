package br.ufms.zycle.model.negocio;

import br.ufms.zycle.model.*;
import br.ufms.zycle.model.dao.GerenciadorBD;

import java.time.LocalDateTime;
import java.util.List;

public class GerenciadoraLocacao {
    private final GerenciadorBD gerenciadorBD = GerenciadorBD.getInstancia();

    public void cadastrarCliente(String cpf, String nome, String endereco, String telefone, String email) {
        if (cpf == null || cpf.trim().isEmpty() || nome == null || nome.trim().isEmpty()) {
            throw new IllegalArgumentException("CPF e nome são obrigatórios.");
        }
        Cliente cliente = new Cliente(
                cpf.trim(),
                nome.trim(),
                texto(endereco),
                texto(telefone),
                texto(email));
        gerenciadorBD.salvarCliente(cliente);
    }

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
        if (dataHoraInicio == null || dataHoraPrevisaoTermino == null || !dataHoraPrevisaoTermino.isAfter(dataHoraInicio)) {
            throw new IllegalArgumentException("A previsão de término deve ser posterior ao início.");
        }
        if (Double.isNaN(valorTotal) || Double.isInfinite(valorTotal) || valorTotal <= 0) {
            throw new IllegalArgumentException("O valor total da locação deve ser maior que zero.");
        }
        if (formaPagamento == null || formaPagamento.trim().isEmpty()) {
            throw new IllegalArgumentException("Informe a forma de pagamento.");
        }

        Locacao loc = new Locacao(dataHoraInicio, dataHoraPrevisaoTermino, valorTotal);
        loc.associarCliente(cli);
        loc.associarBicicleta(bike);
        loc.associarFuncionario(func);
        Pagamento pag = loc.finalizarLocacao(formaPagamento);

        return gerenciadorBD.registrarLocacaoAtomica(loc, pag);
    }

    public double calcularValorTotal(String codigoBicicleta, LocalDateTime dataHoraInicio, LocalDateTime dataHoraPrevisaoTermino) {
        Bicicleta bike = gerenciadorBD.obterBicicleta(codigoBicicleta);
        if (bike == null) {
            throw new IllegalArgumentException("Bicicleta não encontrada.");
        }
        if (dataHoraInicio == null || dataHoraPrevisaoTermino == null || !dataHoraPrevisaoTermino.isAfter(dataHoraInicio)) {
            throw new IllegalArgumentException("A previsão de término deve ser posterior ao início.");
        }
        return Locacao.calcularValorTotal(bike, dataHoraInicio, dataHoraPrevisaoTermino);
    }

    public List<Cliente> listarClientes() { return gerenciadorBD.listarClientes(); }
    public List<Bicicleta> listarBicicletas() { return gerenciadorBD.listarBicicletas(); }
    public List<Bicicleta> listarBicicletasDisponiveis() { return gerenciadorBD.listarBicicletasDisponiveis(); }
    public List<Locacao> listarLocacoes() { return gerenciadorBD.listarLocacoes(); }

    private String texto(String valor) {
        return valor == null ? "" : valor.trim();
    }
}
