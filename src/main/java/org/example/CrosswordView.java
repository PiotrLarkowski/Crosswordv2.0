package org.example;

import javax.swing.*;
import javax.swing.border.LineBorder;
import java.awt.*;
import java.io.File;
import org.example.model.CrosswordBoard;
import org.example.model.WordSlot;
import java.util.List;

public class CrosswordView extends JFrame {
    private final int width = 17;
    private final int height = 13;
    private final JTextField[][] cells = new JTextField[height][width];
    private final CrosswordGenerator generator;

    private JTextField iterationsField;
    private JLabel statusLabel;

    public CrosswordView() {
        this.generator = new CrosswordGenerator(width, height);

        setTitle("Generator Krzyżówek Pro v2.6");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());
        setExtendedState(JFrame.MAXIMIZED_BOTH); // Pełny ekran

        // 1. GÓRNY PANEL STEROWANIA
        JPanel toolbarPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 10));
        toolbarPanel.setBackground(new Color(45, 45, 48));
        toolbarPanel.setBorder(BorderFactory.createMatteBorder(0, 0, 2, 0, Color.BLACK));
        buildToolbar(toolbarPanel);
        add(toolbarPanel, BorderLayout.NORTH);

        // 2. GŁÓWNY PANEL Z SIATKĄ KRZYŻÓWKI
        JPanel gridPanel = new JPanel(new GridLayout(height, width, 1, 1));
        gridPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        gridPanel.setBackground(new Color(30, 30, 30));
        initializeGrid(gridPanel);
        add(gridPanel, BorderLayout.CENTER);

        setVisible(true);
    }

    private void buildToolbar(JPanel toolbar) {
        // Przycisk wyboru pliku ze słowami
        JButton fileButton = new JButton("📁 Wybierz Słownik (.txt)");
        fileButton.setFocusPainted(false);
        fileButton.addActionListener(e -> chooseCustomDictionary());
        toolbar.add(fileButton);

        // Pole wpisywania powtórzeń (iteracji)
        JLabel iterLabel = new JLabel("Limit powtórzeń:");
        iterLabel.setForeground(Color.WHITE);
        iterLabel.setFont(new Font("Arial", Font.BOLD, 14));
        toolbar.add(iterLabel);

        iterationsField = new JTextField("500000", 6);
        iterationsField.setFont(new Font("Arial", Font.PLAIN, 14));
        iterationsField.setHorizontalAlignment(JTextField.CENTER);
        toolbar.add(iterationsField);

        // Główny przycisk generowania układu
        JButton generateButton = new JButton("🔄 GENERUJ UKŁAD");
        generateButton.setBackground(new Color(0, 122, 204));
        generateButton.setForeground(Color.WHITE);
        generateButton.setFont(new Font("Arial", Font.BOLD, 14));
        generateButton.setFocusPainted(false);
        generateButton.addActionListener(e -> runGeneration());
        toolbar.add(generateButton);

        // NOWY PRZYCISK: Resetowanie całej krzyżówki do stanu początkowego
        JButton resetButton = new JButton("🗑️ RESETUJ");
        resetButton.setBackground(new Color(204, 0, 0));
        resetButton.setForeground(Color.WHITE);
        resetButton.setFont(new Font("Arial", Font.BOLD, 14));
        resetButton.setFocusPainted(false);
        resetButton.addActionListener(e -> resetCrossword());
        toolbar.add(resetButton);

        // Etykieta statusu
        statusLabel = new JLabel("Gotowy");
        statusLabel.setForeground(Color.LIGHT_GRAY);
        toolbar.add(statusLabel);
    }

    private void initializeGrid(JPanel panel) {
        String[] szablon = {
                "*******X*X*******",
                "*X*X*X*****X*X*X*",
                "*******X*X*******",
                "*X*X*X*****X*X*X*",
                "******X*XX*******",
                "X*X*X******XX*X*X",
                "******X*XX*******",
                "X*X*X******XXXXXX",
                "******X*XX*XXXXXX",
                "*X*X*X*****XXXXXX",
                "*******X*X*XXXXXX",
                "*X*X*X*****XXXXXX",
                "*******X*X*XXXXXX"
        };

        var board = generator.getBoard();

        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                JTextField field = new JTextField();
                field.setHorizontalAlignment(JTextField.CENTER);
                field.setFont(new Font("Segoe UI", Font.BOLD, 26));
                field.setBorder(new LineBorder(new Color(200, 200, 200), 1));

                if (szablon[y].charAt(x) == 'X') {
                    field.setBackground(Color.BLACK);
                    field.setEditable(false);
                    board.setBlackCell(x, y);
                } else {
                    field.setBackground(Color.WHITE);
                    field.addFocusListener(new java.awt.event.FocusAdapter() {
                        public void focusGained(java.awt.event.FocusEvent evt) {
                            field.setBackground(new Color(230, 242, 255));
                        }
                        public void focusLost(java.awt.event.FocusEvent evt) {
                            field.setBackground(Color.WHITE);
                        }
                    });
                }

                cells[y][x] = field;
                panel.add(field);
            }
        }
    }

    private void chooseCustomDictionary() {
        JFileChooser fileChooser = new JFileChooser();
        int result = fileChooser.showOpenDialog(this);
        if (result == JFileChooser.APPROVE_OPTION) {
            File selectedFile = fileChooser.getSelectedFile();
            generator.reloadRepository(selectedFile);
            statusLabel.setText("Załadowano: " + selectedFile.getName());
            JOptionPane.showMessageDialog(this, "Pomyślnie załadowano nowy plik słownika!");
        }
    }

    private void runGeneration() {
        statusLabel.setText("Generowanie...");
        int userLimit;
        try {
            userLimit = Integer.parseInt(iterationsField.getText().trim());
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Wpisz poprawną liczbę powtórzeń!");
            return;
        }

        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                if (cells[y][x].isEditable()) {
                    cells[y][x].setText("");
                }
            }
        }

        List<WordSlot> slots = generator.getBoard().detectAllSlots();
        long start = System.currentTimeMillis();
        generator.generate(slots, userLimit);
        long koniec = System.currentTimeMillis();

        var board = generator.getBoard();

        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                if (cells[y][x].isEditable()) {
                    char c = board.getCellChar(x, y);
                    if (c != ' ' && c != '#') {
                        cells[y][x].setText(String.valueOf(c));
                    } else {
                        cells[y][x].setText("");
                    }
                }
            }
        }
        statusLabel.setText("Ułożono w " + (koniec - start) + " ms");
    }

    // Wywoływane po kliknięciu przycisku RESETUJ
    private void resetCrossword() {
        generator.getBoard().clearLetters(); // Czyścimy silnik
        initializeViewStates();              // Czyścimy okienka GUI
        statusLabel.setText("Zresetowano układ");
    }

    private void initializeViewStates() {
        String[] szablon = {
                "*******X*X*******",
                "*X*X*X*****X*X*X*",
                "*******X*X*******",
                "*X*X*X*****X*X*X*",
                "******X*XX*******",
                "X*X*X******XX*X*X",
                "******X*XX*******",
                "X*X*X******XXXXXX",
                "******X*XX*XXXXXX",
                "*X*X*X*****XXXXXX",
                "*******X*X*XXXXXX",
                "*X*X*X*****XXXXXX",
                "*******X*X*XXXXXX"
        };
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                if (szablon[y].charAt(x) != 'X') {
                    cells[y][x].setBackground(Color.WHITE);
                    cells[y][x].setEditable(true);
                    cells[y][x].setText("");
                }
            }
        }
    }
}