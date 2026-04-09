package gui;

import simulation.*;
import javax.swing.*;
import java.awt.*;

/**
 * Main GUI application window
 */
public class MainGUI extends JFrame {
    private TrafficSimulation simulation;
    private CityMapPanel mapPanel;
    private ControlPanel controlPanel;
    private StatisticsPanel statsPanel;

    public MainGUI() {
        this.simulation = new TrafficSimulation();

        setupFrame();
        initializeComponents();

        setVisible(true);
    }

    private void setupFrame() {
        setTitle("Smart City Traffic Management System - GUI Mode");
        setSize(1400, 900);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        // Set dark theme
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }

        getContentPane().setBackground(StyleManager.BACKGROUND_DARK);
    }

    private void initializeComponents() {
        setLayout(new BorderLayout(10, 10));

        // Create header panel
        JPanel headerPanel = createHeaderPanel();
        add(headerPanel, BorderLayout.NORTH);

        // Create map panel (center)
        mapPanel = new CityMapPanel(simulation);
        JPanel mapContainer = new JPanel(new BorderLayout());
        mapContainer.setBackground(StyleManager.BACKGROUND_DARK);
        mapContainer.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        mapContainer.add(mapPanel, BorderLayout.CENTER);
        add(mapContainer, BorderLayout.CENTER);

        // Create control panel (west)
        controlPanel = new ControlPanel(simulation, mapPanel);
        JScrollPane controlScroll = new JScrollPane(controlPanel);
        controlScroll.setPreferredSize(new Dimension(350, 0));
        controlScroll.setBorder(BorderFactory.createEmptyBorder());
        controlScroll.getVerticalScrollBar().setUnitIncrement(16);
        add(controlScroll, BorderLayout.WEST);

        // Create statistics panel (east)
        statsPanel = new StatisticsPanel(simulation);
        JScrollPane statsScroll = new JScrollPane(statsPanel);
        statsScroll.setPreferredSize(new Dimension(350, 0));
        statsScroll.setBorder(BorderFactory.createEmptyBorder());
        statsScroll.getVerticalScrollBar().setUnitIncrement(16);
        add(statsScroll, BorderLayout.EAST);

        // Create footer panel
        JPanel footerPanel = createFooterPanel();
        add(footerPanel, BorderLayout.SOUTH);
    }

    private JPanel createHeaderPanel() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(StyleManager.SECONDARY_COLOR);
        header.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));

        // Title
        JLabel titleLabel = new JLabel("🏙 Smart City Traffic Management System");
        titleLabel.setFont(StyleManager.FONT_TITLE);
        titleLabel.setForeground(StyleManager.TEXT_PRIMARY);

        // Subtitle
        JLabel subtitleLabel = new JLabel("Advanced Traffic Simulation with Custom DSA Implementation");
        subtitleLabel.setFont(StyleManager.FONT_NORMAL);
        subtitleLabel.setForeground(StyleManager.TEXT_SECONDARY);

        JPanel titlePanel = new JPanel();
        titlePanel.setLayout(new BoxLayout(titlePanel, BoxLayout.Y_AXIS));
        titlePanel.setBackground(StyleManager.SECONDARY_COLOR);
        titlePanel.add(titleLabel);
        titlePanel.add(Box.createRigidArea(new Dimension(0, 5)));
        titlePanel.add(subtitleLabel);

        header.add(titlePanel, BorderLayout.WEST);

        return header;
    }

    private JPanel createFooterPanel() {
        JPanel footer = new JPanel(new BorderLayout());
        footer.setBackground(StyleManager.BACKGROUND_MEDIUM);
        footer.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));

        JLabel copyrightLabel = new JLabel("© 2026 Smart City Traffic Management System | Developed with Java Swing");
        copyrightLabel.setFont(StyleManager.FONT_SMALL);
        copyrightLabel.setForeground(StyleManager.TEXT_SECONDARY);

        footer.add(copyrightLabel, BorderLayout.WEST);

        // View options
        JPanel viewOptions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        viewOptions.setBackground(StyleManager.BACKGROUND_MEDIUM);

        JCheckBox chkHeatmap = new JCheckBox("Congestion Heatmap", true);
        JCheckBox chkVehicles = new JCheckBox("Show Vehicles", true);
        JCheckBox chkLabels = new JCheckBox("Show Labels", false);

        styleCheckBox(chkHeatmap);
        styleCheckBox(chkVehicles);
        styleCheckBox(chkLabels);

        chkHeatmap.addActionListener(e -> mapPanel.setShowCongestionHeatmap(chkHeatmap.isSelected()));
        chkVehicles.addActionListener(e -> mapPanel.setShowVehicles(chkVehicles.isSelected()));
        chkLabels.addActionListener(e -> mapPanel.setShowLabels(chkLabels.isSelected()));

        viewOptions.add(chkHeatmap);
        viewOptions.add(chkVehicles);
        viewOptions.add(chkLabels);

        footer.add(viewOptions, BorderLayout.EAST);

        return footer;
    }

    private void styleCheckBox(JCheckBox checkBox) {
        checkBox.setFont(StyleManager.FONT_SMALL);
        checkBox.setForeground(StyleManager.TEXT_PRIMARY);
        checkBox.setBackground(StyleManager.BACKGROUND_MEDIUM);
        checkBox.setFocusPainted(false);
    }

    /**
     * Main entry point for GUI mode
     */
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new MainGUI());
    }
}
