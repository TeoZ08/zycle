package br.ufms.zycle.model;

import java.time.LocalDateTime;

public class Manutencao {
    public static final String STATUS_EM_ANDAMENTO = "em_andamento";
    public static final String STATUS_CONCLUIDA = "concluida";

    private final int codigo;
    private String motivo;
    private LocalDateTime dataInicio;
    private LocalDateTime dataTermino;
    private LocalDateTime dataPrevisaoLiberacao;
    private Bicicleta bicicleta;
    private Funcionario funcionario;
    private String status;

    public Manutencao(String motivo, LocalDateTime dataInicio, LocalDateTime dataPrevisaoLiberacao,
                      Bicicleta bicicleta, Funcionario funcionario) {
        this(0, motivo, dataInicio, dataPrevisaoLiberacao, null, bicicleta, funcionario, STATUS_EM_ANDAMENTO);
    }

    public Manutencao(int codigo, String motivo, LocalDateTime dataInicio, LocalDateTime dataPrevisaoLiberacao,
                      LocalDateTime dataTermino, Bicicleta bicicleta, Funcionario funcionario, String status) {
        if (motivo == null || motivo.trim().isEmpty()) {
            throw new IllegalArgumentException("O motivo da manutenção é obrigatório.");
        }
        if (dataInicio == null || dataPrevisaoLiberacao == null) {
            throw new IllegalArgumentException("As datas de início e previsão são obrigatórias.");
        }
        if (!dataPrevisaoLiberacao.isAfter(dataInicio)) {
            throw new IllegalArgumentException("A previsão de liberação deve ser posterior ao início.");
        }
        if (dataTermino != null && dataTermino.isBefore(dataInicio)) {
            throw new IllegalArgumentException("A data de término não pode ser anterior ao início.");
        }
        if (bicicleta == null || funcionario == null) {
            throw new IllegalArgumentException("Bicicleta e funcionário são obrigatórios.");
        }
        this.codigo = codigo;
        this.motivo = motivo.trim();
        this.dataInicio = dataInicio;
        this.dataPrevisaoLiberacao = dataPrevisaoLiberacao;
        this.dataTermino = dataTermino;
        this.bicicleta = bicicleta;
        this.funcionario = funcionario;
        this.status = status == null ? STATUS_EM_ANDAMENTO : status;
    }

    public boolean estaEmAndamento() {
        return STATUS_EM_ANDAMENTO.equals(status);
    }

    public void concluir(LocalDateTime novaDataTermino) {
        if (!estaEmAndamento()) {
            throw new IllegalArgumentException("A manutenção já foi concluída.");
        }
        if (novaDataTermino == null || novaDataTermino.isBefore(dataInicio)) {
            throw new IllegalArgumentException("A data de término deve ser igual ou posterior ao início.");
        }
        this.dataTermino = novaDataTermino;
        this.status = STATUS_CONCLUIDA;
    }

    public int getCodigo() { return codigo; }
    public String getMotivo() { return motivo; }
    public LocalDateTime getDataInicio() { return dataInicio; }
    public LocalDateTime getDataPrevisaoLiberacao() { return dataPrevisaoLiberacao; }
    public LocalDateTime getDataTermino() { return dataTermino; }
    public Bicicleta getBicicleta() { return bicicleta; }
    public Funcionario getFuncionario() { return funcionario; }
    public String getStatusPersistido() { return status; }
    public String getStatus() { return estaEmAndamento() ? "Em andamento" : "Concluída"; }

    @Override
    public String toString() {
        return "Manutenção #" + codigo + " - " + bicicleta.getCodigo() + " (" + getStatus() + ")";
    }
}
