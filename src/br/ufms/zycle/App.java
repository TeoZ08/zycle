package br.ufms.zycle;

import br.ufms.zycle.controller.ZycleController;

import javax.swing.*;

public class App {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            configurarTema();
            ZycleController controller = new ZycleController();
            controller.iniciar();
        });
    }

    private static void configurarTema() {
        boolean flatLafAtivo = configurarFlatLaf();
        if (!flatLafAtivo) {
            try {
                for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                    if ("Nimbus".equals(info.getName())) {
                        UIManager.setLookAndFeel(info.getClassName());
                        break;
                    }
                }
            } catch (Exception ignored) {
            }
        }

        UIManager.put("control", new java.awt.Color(245, 247, 250));
        UIManager.put("nimbusBase", new java.awt.Color(21, 121, 207));
        UIManager.put("nimbusBlueGrey", new java.awt.Color(236, 241, 247));
        UIManager.put("text", new java.awt.Color(32, 39, 54));
        UIManager.put("Button.arc", 14);
        UIManager.put("Component.arc", 14);
        UIManager.put("TextComponent.arc", 12);
        UIManager.put("Component.focusWidth", 1);
        UIManager.put("Component.innerFocusWidth", 0);
        UIManager.put("Table.rowHeight", 36);
        UIManager.put("Table.showHorizontalLines", false);
        UIManager.put("Table.showVerticalLines", false);
        UIManager.put("ScrollBar.width", 10);
        UIManager.put("TabbedPane.showTabSeparators", false);
    }

    private static boolean configurarFlatLaf() {
        try {
            Class<?> flatLightLaf = Class.forName("com.formdev.flatlaf.FlatLightLaf");
            Object retorno = flatLightLaf.getMethod("setup").invoke(null);
            return !(retorno instanceof Boolean) || (Boolean) retorno;
        } catch (Exception ignored) {
            return false;
        }
    }
}
