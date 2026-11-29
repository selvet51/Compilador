package com.mycompany.compilador;

import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        // Swing pide crear las ventanas en su propio hilo.
        SwingUtilities.invokeLater(() -> new FrameLexico("Compilador"));
    }
}
