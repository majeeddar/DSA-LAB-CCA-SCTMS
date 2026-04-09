package gui;

import simulation.*;
import javax.swing.*;
import java.awt.*;

/**
 * Statistics display panel
 */
public class StatisticsPanel extends JPanel {
    private TrafficSimulation simulation;
    private JLabel[] statLabels;
    private Timer updateTimer;

    public StatisticsPanel(TrafficSimulation simulation) {
        this.simulation = simulation;

        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBackground(StyleManager.BACKGROUND_MEDIUM);
        setBorder(StyleManager.createPanelBorder("Real-Time Statistics"));

        initializeComponents();
        setupUpdateTimer();
    }

    private void initializeComponents() {
        String[] statNames = {
                "Simulation Time:",
                "Active Vehicles:",
                "Total Spawned:",
                "Emergency Vehicles:",
                "Congestion Level:",
                "Weather:",
                "Average Speed:",
                "Completed Trips:"
        };

        statLabels = new JLabel[statNames.length];

        for (int i = 0; i < statNames.length; i++) {
            JPanel statRow = new JPanel(new BorderLayout(10, 5));
            statRow.setBackground(StyleManager.BACKGROUND_MEDIUM);
            statRow.setMaximumSize(new Dimension(300, 30));

            JLabel nameLabel = new JLabel(statNames[i]);
            nameLabel.setFont(StyleManager.FONT_NORMAL);
            nameLabel.setForeground(StyleManager.TEXT_SECONDARY);

            statLabels[i] = new JLabel("0");
            statLabels[i].setFont(StyleManager.FONT_SUBHEADER);
            statLabels[i].setForeground(StyleManager.TEXT_PRIMARY);

            statRow.add(nameLabel, BorderLayout.WEST);
            statRow.add(statLabels[i], BorderLayout.EAST);

            add(statRow);
            add(Box.createRigidArea(new Dimension(0, 5)));
        }

        // Add congestion progress bar
        add(Box.createRigidArea(new Dimension(0, 10)));
        JLabel lblCongestionBar = new JLabel("Congestion Meter:");
        lblCongestionBar.setFont(StyleManager.FONT_NORMAL);
        lblCongestionBar.setForeground(StyleManager.TEXT_SECONDARY);
        lblCongestionBar.setAlignmentX(Component.LEFT_ALIGNMENT);
        add(lblCongestionBar);

        JProgressBar congestionBar = new JProgressBar(0, 100);
        congestionBar.setStringPainted(true);
        congestionBar.setBackground(StyleManager.BACKGROUND_DARK);
        congestionBar.setForeground(StyleManager.WARNING_COLOR);
        congestionBar.setMaximumSize(new Dimension(280, 25));
        congestionBar.setAlignmentX(Component.LEFT_ALIGNMENT);
        add(congestionBar);
    }

    private void setupUpdateTimer() {
        updateTimer = new Timer(500, e -> updateStatistics());
        updateTimer.start();
    }

    private void updateStatistics() {
        // Simulation time
        statLabels[0].setText(simulation.getCurrentTimeStep() + " steps");

        // Active vehicles
        int activeVehicles = simulation.getVehicles().size();
        statLabels[1].setText(String.valueOf(activeVehicles));
        statLabels[1].setForeground(activeVehicles > 50 ? StyleManager.WARNING_COLOR : StyleManager.TEXT_PRIMARY);

        // Total spawned
        statLabels[2].setText(String.valueOf(simulation.getTotalVehiclesSpawned()));

        // Emergency vehicles
        int emergencyCount = simulation.getEmergencyManager().getEmergencyVehicleCount();
        statLabels[3].setText(String.valueOf(emergencyCount));
        statLabels[3].setForeground(emergencyCount > 0 ? StyleManager.DANGER_COLOR : StyleManager.TEXT_PRIMARY);

        // Congestion level
        int congestion = simulation.getCongestionManager().getCongestionLevel();
        statLabels[4].setText(congestion + "%");
        statLabels[4].setForeground(StyleManager.getCongestionColor(congestion));

        // Weather
        String weather = simulation.getWeatherSimulator().getWeatherDescription();
        statLabels[5].setText(weather);

        // Average speed
        double avgSpeed = simulation.getAnalyzer().getAverageSpeed();
        statLabels[6].setText(String.format("%.1f km/h", avgSpeed));

        // Completed trips
        statLabels[7].setText(String.valueOf(simulation.getAnalyzer().getTotalVehiclesProcessed()));

        // Update congestion bar
        Component[] components = getComponents();
        for (Component comp : components) {
            if (comp instanceof JProgressBar) {
                JProgressBar bar = (JProgressBar) comp;
                bar.setValue(congestion);
                bar.setForeground(StyleManager.getCongestionColor(congestion));
            }
        }
    }

    public void stopUpdates() {
        if (updateTimer != null) {
            updateTimer.stop();
        }
    }
}
