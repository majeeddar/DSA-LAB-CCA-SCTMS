package gui;

import simulation.*;
import models.*;
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

/**
 * Control panel for simulation controls
 */
public class ControlPanel extends JPanel {
    private TrafficSimulation simulation;
    private CityMapPanel mapPanel;
    private Timer simulationTimer;

    private JButton btnStart, btnPause, btnReset, btnStep;
    private JSlider sliderSpeed, sliderSpawnRate;
    private JComboBox<String> comboWeather;
    private JLabel lblStatus, lblSpeed, lblSpawnRate;

    public ControlPanel(TrafficSimulation simulation, CityMapPanel mapPanel) {
        this.simulation = simulation;
        this.mapPanel = mapPanel;

        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBackground(StyleManager.BACKGROUND_MEDIUM);
        setBorder(StyleManager.createPanelBorder("Simulation Controls"));

        initializeComponents();
        setupTimer();
    }

    private void initializeComponents() {
        // Status label
        lblStatus = new JLabel("Status: Stopped");
        lblStatus.setFont(StyleManager.FONT_SUBHEADER);
        lblStatus.setForeground(StyleManager.TEXT_PRIMARY);
        lblStatus.setAlignmentX(Component.LEFT_ALIGNMENT);
        add(lblStatus);
        add(Box.createRigidArea(new Dimension(0, 10)));

        // Button panel
        JPanel buttonPanel = new JPanel(new GridLayout(2, 2, 10, 10));
        buttonPanel.setBackground(StyleManager.BACKGROUND_MEDIUM);
        buttonPanel.setMaximumSize(new Dimension(300, 100));

        btnStart = createStyledButton("▶ Start", StyleManager.SUCCESS_COLOR);
        btnPause = createStyledButton("⏸ Pause", StyleManager.WARNING_COLOR);
        btnReset = createStyledButton("🔄 Reset", StyleManager.DANGER_COLOR);
        btnStep = createStyledButton("▶ Step", StyleManager.PRIMARY_COLOR);

        btnStart.addActionListener(e -> startSimulation());
        btnPause.addActionListener(e -> pauseSimulation());
        btnReset.addActionListener(e -> resetSimulation());
        btnStep.addActionListener(e -> stepSimulation());

        buttonPanel.add(btnStart);
        buttonPanel.add(btnPause);
        buttonPanel.add(btnReset);
        buttonPanel.add(btnStep);

        add(buttonPanel);
        add(Box.createRigidArea(new Dimension(0, 15)));

        // Speed slider
        JPanel speedPanel = createSliderPanel("Simulation Speed", 1, 10, 1);
        sliderSpeed = (JSlider) speedPanel.getComponent(2);
        lblSpeed = (JLabel) speedPanel.getComponent(1);
        sliderSpeed.addChangeListener(e -> {
            int speed = sliderSpeed.getValue();
            simulation.setSimulationSpeed(speed);
            lblSpeed.setText("Speed: " + speed + "x");
            if (simulationTimer != null) {
                simulationTimer.setDelay(1000 / speed);
            }
        });
        add(speedPanel);
        add(Box.createRigidArea(new Dimension(0, 10)));

        // Spawn rate slider
        JPanel spawnPanel = createSliderPanel("Vehicle Spawn Rate", 0, 100, 30);
        sliderSpawnRate = (JSlider) spawnPanel.getComponent(2);
        lblSpawnRate = (JLabel) spawnPanel.getComponent(1);
        sliderSpawnRate.addChangeListener(e -> {
            double rate = sliderSpawnRate.getValue() / 100.0;
            simulation.setVehicleSpawnRate(rate);
            lblSpawnRate.setText("Rate: " + String.format("%.2f", rate));
        });
        add(spawnPanel);
        add(Box.createRigidArea(new Dimension(0, 15)));

        // Weather selection
        JPanel weatherPanel = new JPanel(new BorderLayout(5, 5));
        weatherPanel.setBackground(StyleManager.BACKGROUND_MEDIUM);
        weatherPanel.setMaximumSize(new Dimension(300, 60));

        JLabel lblWeather = new JLabel("Weather:");
        lblWeather.setFont(StyleManager.FONT_NORMAL);
        lblWeather.setForeground(StyleManager.TEXT_PRIMARY);

        String[] weatherOptions = { "CLEAR", "RAIN", "SNOW", "FOG" };
        comboWeather = new JComboBox<>(weatherOptions);
        comboWeather.setFont(StyleManager.FONT_NORMAL);
        comboWeather.addActionListener(e -> {
            String selected = (String) comboWeather.getSelectedItem();
            WeatherSimulator.WeatherCondition weather = WeatherSimulator.WeatherCondition.valueOf(selected);
            simulation.getWeatherSimulator().setCurrentWeather(weather);
        });

        weatherPanel.add(lblWeather, BorderLayout.NORTH);
        weatherPanel.add(comboWeather, BorderLayout.CENTER);
        add(weatherPanel);
        add(Box.createRigidArea(new Dimension(0, 15)));

        // Emergency vehicle button
        JButton btnEmergency = createStyledButton("🚨 Spawn Emergency", StyleManager.DANGER_COLOR);
        btnEmergency.addActionListener(e -> spawnEmergencyVehicle());
        add(btnEmergency);
    }

    private JPanel createSliderPanel(String title, int min, int max, int initial) {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(StyleManager.BACKGROUND_MEDIUM);
        panel.setMaximumSize(new Dimension(300, 60));

        JLabel lblTitle = new JLabel(title + ":");
        lblTitle.setFont(StyleManager.FONT_NORMAL);
        lblTitle.setForeground(StyleManager.TEXT_PRIMARY);
        lblTitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblValue = new JLabel(title + ": " + initial);
        lblValue.setFont(StyleManager.FONT_SMALL);
        lblValue.setForeground(StyleManager.TEXT_SECONDARY);
        lblValue.setAlignmentX(Component.LEFT_ALIGNMENT);

        JSlider slider = new JSlider(min, max, initial);
        slider.setBackground(StyleManager.BACKGROUND_MEDIUM);
        slider.setForeground(StyleManager.PRIMARY_COLOR);
        slider.setAlignmentX(Component.LEFT_ALIGNMENT);

        panel.add(lblTitle);
        panel.add(lblValue);
        panel.add(slider);

        return panel;
    }

    private JButton createStyledButton(String text, Color color) {
        JButton button = new JButton(text);
        button.setFont(StyleManager.FONT_NORMAL);
        button.setBackground(color);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setOpaque(true);
        button.setMaximumSize(new Dimension(150, 40));

        // Hover effect
        button.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
                button.setBackground(StyleManager.lighten(color, 0.2));
            }

            public void mouseExited(MouseEvent e) {
                button.setBackground(color);
            }
        });

        return button;
    }

    private void setupTimer() {
        simulationTimer = new Timer(1000, e -> {
            simulation.step();
            mapPanel.repaint();
            updateStatus();
        });
    }

    private void startSimulation() {
        if (simulation.getCityGraph().getIntersectionCount() == 0) {
            simulation.initializeCityNetwork();
        }
        simulation.start();
        simulationTimer.start();
        lblStatus.setText("Status: Running");
        lblStatus.setForeground(StyleManager.SUCCESS_COLOR);
    }

    private void pauseSimulation() {
        simulation.pause();
        simulationTimer.stop();
        lblStatus.setText("Status: Paused");
        lblStatus.setForeground(StyleManager.WARNING_COLOR);
    }

    private void resetSimulation() {
        simulation.reset();
        simulationTimer.stop();
        mapPanel.repaint();
        lblStatus.setText("Status: Reset");
        lblStatus.setForeground(StyleManager.TEXT_SECONDARY);
    }

    private void stepSimulation() {
        if (simulation.getCityGraph().getIntersectionCount() == 0) {
            simulation.initializeCityNetwork();
        }
        simulation.step();
        mapPanel.repaint();
        updateStatus();
    }

    private void spawnEmergencyVehicle() {
        datastructures.LinkedList<models.Intersection> intersections = simulation.getCityGraph().getAllIntersections();

        if (intersections.size() < 2) {
            JOptionPane.showMessageDialog(this, "Not enough intersections!",
                    "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        Intersection start = intersections.get(0);
        Intersection dest = intersections.get(intersections.size() - 1);

        String id = "EMG" + simulation.getTotalVehiclesSpawned();
        Vehicle emergency = new Vehicle(id, Vehicle.VehicleType.EMERGENCY, start, dest);

        datastructures.LinkedList<Intersection> route = algorithms.DijkstraAlgorithm.findShortestPath(
                simulation.getCityGraph(), start.getId(), dest.getId());
        emergency.updateRoute(route);

        simulation.getVehicles().put(id, emergency);
        simulation.getEmergencyManager().registerEmergencyVehicle(emergency);

        JOptionPane.showMessageDialog(this, "Emergency vehicle spawned: " + id,
                "Success", JOptionPane.INFORMATION_MESSAGE);
    }

    private void updateStatus() {
        if (simulation.isRunning()) {
            lblStatus.setText("Status: Running - Step " + simulation.getCurrentTimeStep());
        }
    }
}
