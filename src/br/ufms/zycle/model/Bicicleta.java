package br.ufms.zycle.model;

public class Bicicleta {
    private String codigo;
    private String modelo;
    private String marca;
    private String categoria;
    private double valorDiaria;
    private String situacao;

    public Bicicleta(String codigo, String modelo, String marca, String categoria, double valorDiaria, String situacao) {
        this.codigo = codigo;
        this.modelo = modelo;
        this.marca = marca;
        this.categoria = categoria;
        this.valorDiaria = valorDiaria;
        this.situacao = situacao;
    }

    public String getCodigo() { return codigo; }
    public String getModelo() { return modelo; }
    public String getMarca() { return marca; }
    public String getCategoria() { return categoria; }
    public double getValorDiaria() { return valorDiaria; }
    public String getSituacao() { return situacao; }

    public boolean estaDisponivel() {
        return "disponivel".equalsIgnoreCase(situacao) || "disponível".equalsIgnoreCase(situacao);
    }

    public void mudarSituacao(String situacao) {
        this.situacao = situacao;
    }

    @Override
    public String toString() {
        return codigo + " - " + modelo + " (" + situacao + ")";
    }
}
