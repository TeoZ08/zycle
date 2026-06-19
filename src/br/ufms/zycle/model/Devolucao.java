package br.ufms.zycle.model;

import java.time.LocalDateTime;

public class Devolucao {
    private final int codigo;
    private LocalDateTime dataDevolucao;
    private String situacaoBicicleta;
    private Locacao locacao;
    private Funcionario funcionario;

    public Devolucao(LocalDateTime dataDevolucao, String situacaoBicicleta, Locacao locacao, Funcionario funcionario) {
        this(0, dataDevolucao, situacaoBicicleta, locacao, funcionario);
    }

    public Devolucao(int codigo, LocalDateTime dataDevolucao, String situacaoBicicleta, Locacao locacao, Funcionario funcionario) {
        this.codigo = codigo;
        this.dataDevolucao = dataDevolucao;
        this.situacaoBicicleta = situacaoBicicleta;
        this.locacao = locacao;
        this.funcionario = funcionario;
    }

    public int getCodigo() { return codigo; }
    public LocalDateTime getDataDevolucao() { return dataDevolucao; }
    public String getSituacaoBicicleta() { return situacaoBicicleta; }
    public Locacao getLocacao() { return locacao; }
    public Funcionario getFuncionario() { return funcionario; }
}
