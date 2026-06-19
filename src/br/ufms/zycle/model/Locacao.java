package br.ufms.zycle.model;

import java.time.Duration;
import java.time.LocalDateTime;

public class Locacao {
    public static final String STATUS_EM_ANDAMENTO = "em_andamento";
    public static final String STATUS_ENCERRADA = "encerrada";

    private int codigo;
    private LocalDateTime dataHoraInicio;
    private LocalDateTime dataHoraPrevisaoTermino;
    private double valorTotal;
    private String status;
    private Cliente cliente;
    private Bicicleta bicicleta;
    private Funcionario funcionario;
    private Pagamento pagamento;

    public Locacao(LocalDateTime dataHoraInicio, LocalDateTime dataHoraPrevisaoTermino, double valorTotal) {
        this(0, dataHoraInicio, dataHoraPrevisaoTermino, valorTotal, STATUS_EM_ANDAMENTO,
                null, null, null, null);
    }

    public Locacao(int codigo, LocalDateTime dataHoraInicio, LocalDateTime dataHoraPrevisaoTermino,
                   double valorTotal, String status, Cliente cliente, Bicicleta bicicleta,
                   Funcionario funcionario, Pagamento pagamento) {
        this.codigo = codigo;
        this.dataHoraInicio = dataHoraInicio;
        this.dataHoraPrevisaoTermino = dataHoraPrevisaoTermino;
        this.valorTotal = valorTotal;
        this.status = status;
        this.cliente = cliente;
        this.bicicleta = bicicleta;
        this.funcionario = funcionario;
        this.pagamento = pagamento;
    }

    public void associarCliente(Cliente cliente) { this.cliente = cliente; }
    public void associarBicicleta(Bicicleta bicicleta) { this.bicicleta = bicicleta; }
    public void associarFuncionario(Funcionario funcionario) { this.funcionario = funcionario; }

    public Pagamento finalizarLocacao(String formaPagamento) {
        this.pagamento = new Pagamento(formaPagamento, valorTotal);
        this.bicicleta.mudarSituacao("locada");
        return pagamento;
    }

    public void encerrar() {
        this.status = STATUS_ENCERRADA;
    }

    public static double calcularValorTotal(Bicicleta bicicleta, LocalDateTime inicio, LocalDateTime previsaoTermino) {
        long horas = Math.max(1, Duration.between(inicio, previsaoTermino).toHours());
        double diasCobrados = Math.ceil(horas / 24.0);
        return diasCobrados * bicicleta.getValorDiaria();
    }

    public int getCodigo() { return codigo; }
    public LocalDateTime getDataHoraInicio() { return dataHoraInicio; }
    public LocalDateTime getDataHoraPrevisaoTermino() { return dataHoraPrevisaoTermino; }
    public double getValorTotal() { return valorTotal; }
    public String getStatus() {
        return STATUS_EM_ANDAMENTO.equals(status) ? "Em andamento" : "Encerrada";
    }
    public String getStatusPersistido() { return status; }
    public boolean estaEmAndamento() { return STATUS_EM_ANDAMENTO.equals(status); }
    public Cliente getCliente() { return cliente; }
    public Bicicleta getBicicleta() { return bicicleta; }
    public Funcionario getFuncionario() { return funcionario; }
    public Pagamento getPagamento() { return pagamento; }

    @Override
    public String toString() {
        return "Locação #" + codigo + " - " + cliente.getNome() + " / " + bicicleta.getCodigo();
    }
}
