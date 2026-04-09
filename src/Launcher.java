import gui.MainGUI;
import console.ConsoleInterface;
import javax.swing.*;
import java.awt.*;


public class Launcher {

    public static void main(String[] args) {
        
        SwingUtilities.invokeLater(() -> showModeSelection());
    }

    private static void showModeSelection() {
      
        JDialog dialog = new JDialog();
        dialog.setTitle("Smart City Traffic Management System - Mode Selection");
        dialog.setModal(true);
        dialog.setSize(500, 350);
        dialog.setLocationRelativeTo(null);
        dialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        dialog.setResizable(false);

        
        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BorderLayout(20, 20));
        mainPanel.setBackground(new Color(18, 18, 18));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30));

        
        JPanel titlePanel = new JPanel();
        titlePanel.setLayout(new BoxLayout(titlePanel, BoxLayout.Y_AXIS));
        titlePanel.setBackground(new Color(18, 18, 18));

        JLabel titleLabel = new JLabel("Smart City Traffic Management System");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 20));
        titleLabel.setForeground(new Color(33, 150, 243));
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel subtitleLabel = new JLabel("Select Your Interface Mode");
        subtitleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        subtitleLabel.setForeground(new Color(189, 189, 189));
        subtitleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        titlePanel.add(titleLabel);
        titlePanel.add(Box.createRigidArea(new Dimension(0, 10)));
        titlePanel.add(subtitleLabel);

        
        JPanel buttonPanel = new JPanel(new GridLayout(2, 1, 0, 15));
        buttonPanel.setBackground(new Color(18, 18, 18));

        
        JButton btnGUI = new JButton("🖥 GUI Mode");
        btnGUI.setFont(new Font("Segoe UI", Font.BOLD, 16));
        btnGUI.setBackground(new Color(33, 150, 243));
        btnGUI.setForeground(Color.WHITE);
        btnGUI.setFocusPainted(false);
        btnGUI.setBorderPainted(false);
        btnGUI.setPreferredSize(new Dimension(400, 60));
        btnGUI.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnGUI.addActionListener(e -> {
            dialog.dispose();
            launchGUI();
        });

        
        JButton btnConsole = new JButton("⌨ Console Mode");
        btnConsole.setFont(new Font("Segoe UI", Font.BOLD, 16));
        btnConsole.setBackground(new Color(76, 175, 80));
        btnConsole.setForeground(Color.WHITE);
        btnConsole.setFocusPainted(false);
        btnConsole.setBorderPainted(false);
        btnConsole.setPreferredSize(new Dimension(400, 60));
        btnConsole.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnConsole.addActionListener(e -> {
            dialog.dispose();
            launchConsole();
        });

        
        addHoverEffect(btnGUI, new Color(33, 150, 243), new Color(66, 165, 245));
        addHoverEffect(btnConsole, new Color(76, 175, 80), new Color(102, 187, 106));

        buttonPanel.add(btnGUI);
        buttonPanel.add(btnConsole);

        
        JPanel infoPanel = new JPanel();
        infoPanel.setBackground(new Color(18, 18, 18));
        JLabel infoLabel = new JLabel("<html><center>GUI Mode: Visual interface with interactive controls<br>" +
                "Console Mode: Text-based interface with menu system</center></html>");
        infoLabel.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        infoLabel.setForeground(new Color(150, 150, 150));
        infoPanel.add(infoLabel);

        mainPanel.add(titlePanel, BorderLayout.NORTH);
        mainPanel.add(buttonPanel, BorderLayout.CENTER);
        mainPanel.add(infoPanel, BorderLayout.SOUTH);

        dialog.add(mainPanel);
        dialog.setVisible(true);
    }

    private static void addHoverEffect(JButton button, Color normalColor, Color hoverColor) {
        button.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                button.setBackground(hoverColor);
            }

            public void mouseExited(java.awt.event.MouseEvent evt) {
                button.setBackground(normalColor);
            }
        });
    }

    private static void launchGUI() {
        System.out.println("Launching GUI Mode...");
        SwingUtilities.invokeLater(() -> new MainGUI());
    }

    private static void launchConsole() {
        System.out.println("Launching Console Mode...\n");
        Thread consoleThread = new Thread(() -> {
            ConsoleInterface console = new ConsoleInterface();
            console.run();
        });
        consoleThread.start();
    }
}

