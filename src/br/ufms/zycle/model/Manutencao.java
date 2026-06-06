package br.ufms.zycle.model;

import java.time.LocalDateTime;

public class Manutencao {
    private String motivo;
    private LocalDateTime dataInicio;
    private LocalDateTime dataFinal;
    private LocalDateTime dataPrevisaoLiberacao;
    private Bicicleta bicicleta;
    private Funcionario funcionario;

    public Manutencao(String motivo, LocalDateTime dataInicio, LocalDateTime dataPrevisaoLiberacao,
                      Bicicleta bicicleta, Funcionario funcionario) {
        this.motivo = motivo;
        this.dataInicio = dataInicio;
        this.dataPrevisaoLiberacao = dataPrevisaoLiberacao;
        this.bicicleta = bicicleta;
        this.funcionario = funcionario;
    }
}
