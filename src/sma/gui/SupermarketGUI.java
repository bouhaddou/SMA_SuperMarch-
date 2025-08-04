package sma.gui;

import javax.swing.*;
import java.awt.*;

public class SupermarketGUI extends JFrame {
    private JTextArea logArea; 
    private JButton addClientButton;

    public SupermarketGUI() {
        setTitle("Simulation Supermarché - SMA (JADE)");
        setSize(600, 400);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        logArea = new JTextArea();
        logArea.setEditable(false);
        JScrollPane scrollPane = new JScrollPane(logArea);

        addClientButton = new JButton("Ajouter un Client");
        addClientButton.addActionListener(e -> {
            // Envoie une commande au conteneur JADE pour ajouter un agent
            Main.launchClientAgent();  // Voir ci-dessous
        });

        JPanel controlPanel = new JPanel();
        controlPanel.add(addClientButton);

        getContentPane().add(scrollPane, BorderLayout.CENTER);
        getContentPane().add(controlPanel, BorderLayout.SOUTH);
    }

    public void log(String message) {
        logArea.append(message + "\n");
    }
}
