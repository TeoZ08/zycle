package br.ufms.zycle.model;

public class Pagamento {
    private String forma;
    private double valor;
    private boolean aprovado;

    public Pagamento(String forma, double valor) {
        this.forma = forma;
        this.valor = valor;
        this.aprovado = true;
    }

    public String getForma() { return forma; }
    public double getValor() { return valor; }
    public boolean isAprovado() { return aprovado; }

    @Override
    public String toString() {
        return forma + " - R$ " + String.format("%.2f", valor);
    }
}
