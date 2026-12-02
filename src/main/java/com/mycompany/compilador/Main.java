package com.mycompany.compilador;

import com.formdev.flatlaf.FlatDarkLaf;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            aplicarTema();
            new FrameLexico("Compilador");
        });
    }

    /** Tema oscuro (FlatLaf) para toda la interfaz, con esquinas redondeadas y barras de desplazamiento delgadas. */
    public static void aplicarTema() {
        FlatDarkLaf.setup();
        UIManager.put("Component.arc", 8);
        UIManager.put("Button.arc", 8);
        UIManager.put("TextComponent.arc", 6);
        UIManager.put("ScrollBar.showButtons", false);
        UIManager.put("ScrollBar.width", 12);
        UIManager.put("Table.showHorizontalLines", false);
        UIManager.put("Table.showVerticalLines", true);
    }
}
