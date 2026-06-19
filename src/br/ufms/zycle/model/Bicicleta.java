package br.ufms.zycle.model;

import java.text.Normalizer;
import java.util.Locale;

public class Bicicleta {
    public static final String SITUACAO_DISPONIVEL = "disponivel";
    public static final String SITUACAO_LOCADA = "locada";
    public static final String SITUACAO_EM_MANUTENCAO = "em_manutencao";

    private final String codigo;
    private String modelo;
    private String marca;
    private String categoria;
    private double valorDiaria;
    private String situacao;

    public Bicicleta(String codigo, String modelo, String marca, String categoria, double valorDiaria, String situacao) {
        this.codigo = textoObrigatorio(codigo, "Código").toUpperCase(Locale.ROOT);
        alterarDados(modelo, marca, categoria, valorDiaria);
        mudarSituacao(situacao);
    }

    public String getCodigo() { return codigo; }
    public String getModelo() { return modelo; }
    public String getMarca() { return marca; }
    public String getCategoria() { return categoria; }
    public double getValorDiaria() { return valorDiaria; }
    public String getSituacao() { return situacao; }

    public boolean estaDisponivel() {
        return SITUACAO_DISPONIVEL.equals(situacao);
    }

    public void alterarDados(String modelo, String marca, String categoria, double valorDiaria) {
        this.modelo = textoObrigatorio(modelo, "Modelo");
        this.marca = textoObrigatorio(marca, "Marca");
        this.categoria = textoObrigatorio(categoria, "Categoria");
        if (Double.isNaN(valorDiaria) || Double.isInfinite(valorDiaria) || valorDiaria <= 0) {
            throw new IllegalArgumentException("O valor da diária deve ser maior que zero.");
        }
        this.valorDiaria = valorDiaria;
    }

    public void mudarSituacao(String novaSituacao) {
        String situacaoNormalizada = normalizarSituacao(novaSituacao);
        if (!SITUACAO_DISPONIVEL.equals(situacaoNormalizada)
                && !SITUACAO_LOCADA.equals(situacaoNormalizada)
                && !SITUACAO_EM_MANUTENCAO.equals(situacaoNormalizada)) {
            throw new IllegalArgumentException("Situação da bicicleta inválida.");
        }
        this.situacao = situacaoNormalizada;
    }

    public String getSituacaoExibicao() {
        return switch (situacao) {
            case SITUACAO_DISPONIVEL -> "Disponível";
            case SITUACAO_LOCADA -> "Locada";
            case SITUACAO_EM_MANUTENCAO -> "Em manutenção";
            default -> situacao;
        };
    }

    private static String textoObrigatorio(String valor, String campo) {
        if (valor == null || valor.trim().isEmpty()) {
            throw new IllegalArgumentException(campo + " é obrigatório.");
        }
        return valor.trim();
    }

    private static String normalizarSituacao(String valor) {
        if (valor == null) {
            return "";
        }
        String texto = Normalizer.normalize(valor.trim().toLowerCase(Locale.ROOT), Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "")
                .replace('-', '_')
                .replace(' ', '_');
        return "em_manutencao".equals(texto) ? SITUACAO_EM_MANUTENCAO : texto;
    }

    @Override
    public String toString() {
        return codigo + " - " + modelo + " (" + getSituacaoExibicao() + ")";
    }
}
