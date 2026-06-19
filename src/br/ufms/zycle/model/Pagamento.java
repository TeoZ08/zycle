package br.ufms.zycle.model;

public class Pagamento {
    private final int codigo;
    private String forma;
    private double valor;
    private boolean aprovado;

    public Pagamento(String forma, double valor) {
        this(0, forma, valor, true);
    }

    public Pagamento(int codigo, String forma, double valor, boolean aprovado) {
        this.codigo = codigo;
        this.forma = forma;
        this.valor = valor;
        this.aprovado = aprovado;
    }

    public int getCodigo() { return codigo; }
    public String getForma() { return forma; }
    public double getValor() { return valor; }
    public boolean isAprovado() { return aprovado; }

    @Override
    public String toString() {
        return forma + " - R$ " + String.format("%.2f", valor);
    }
}
