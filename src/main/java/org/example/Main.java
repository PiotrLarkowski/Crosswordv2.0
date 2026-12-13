package org.example;

import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        // Uruchamianie okna Swing w bezpiecznym wątku graficznym
        SwingUtilities.invokeLater(() -> new CrosswordView());
    }
}