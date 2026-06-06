package br.ufms.zycle.view;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public final class Formatadores {
    public static final DateTimeFormatter DATA_HORA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private Formatadores() {}

    public static String dinheiro(double valor) {
        return "R$ " + String.format("%.2f", valor);
    }

    public static String dataHora(LocalDateTime data) {
        return data == null ? "" : data.format(DATA_HORA);
    }
}
