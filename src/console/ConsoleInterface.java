package console;

import simulation.*;
import models.*;
import datastructures.*;
import java.util.Scanner;


public class ConsoleInterface {
    private TrafficSimulation simulation;
    private ConsoleVisualizer visualizer;
    private ConsoleReporter reporter;
    private Scanner scanner;
    private boolean running;

    public ConsoleInterface() {
        this.simulation = new TrafficSimulation();
        this.visualizer = new ConsoleVisualizer();
        this.reporter = new ConsoleReporter();
        this.scanner = new Scanner(System.in);
        this.running = true;
    }

    
    public void run() {
        displayWelcome();

        while (running) {
            displayMenu();
            int choice = getChoice();
            processChoice(choice);
        }

        scanner.close();
    }

    
    private void displayWelcome() {
        System.out.println("\n╔═══════════════════════════════════════════════════════════╗");
        System.out.println("║   SMART CITY TRAFFIC MANAGEMENT SYSTEM - CONSOLE MODE    ║");
        System.out.println("║                                                           ║");
        System.out.println("║   Advanced Traffic Simulation with DSA Implementation     ║");
        System.out.println("╚═══════════════════════════════════════════════════════════╝\n");
    }

    
    private void displayMenu() {
        System.out.println("\n┌─────────────────── MAIN MENU ───────────────────┐");
        System.out.println("│                                                 │");
        System.out.println("│  1.  Initialize City Network                    │");
        System.out.println("│  2.  Start Simulation                           │");
        System.out.println("│  3.  Pause Simulation                           │");
        System.out.println("│  4.  Run Simulation Steps                       │");
        System.out.println("│  5.  Reset Simulation                           │");
        System.out.println("│  6.  View City Map                              │");
        System.out.println("│  7.  View Active Vehicles                       │");
        System.out.println("│  8.  View Traffic Statistics                    │");
        System.out.println("│  9.  View Congestion Report                     │");
        System.out.println("│  10. Spawn Emergency Vehicle                    │");
        System.out.println("│  11. Change Weather Conditions                  │");
        System.out.println("│  12. Generate Analysis Report                   │");
        System.out.println("│  13. Adjust Simulation Settings                 │");
        System.out.println("│  14. View Graph Information                     │");
        System.out.println("│  0.  Exit                                       │");
        System.out.println("│                                                 │");
        System.out.println("└─────────────────────────────────────────────────┘");
        System.out.print("\nEnter your choice: ");
    }

    
    private int getChoice() {
        try {
            return scanner.nextInt();
        } catch (Exception e) {
            scanner.nextLine(); 
            return -1;
        }
    }

    
    private void processChoice(int choice) {
        scanner.nextLine(); 
        switch (choice) {
            case 1:
                initializeCity();
                break;
            case 2:
                startSimulation();
                break;
            case 3:
                pauseSimulation();
                break;
            case 4:
                runSteps();
                break;
            case 5:
                resetSimulation();
                break;
            case 6:
                viewCityMap();
                break;
            case 7:
                viewVehicles();
                break;
            case 8:
                viewStatistics();
                break;
            case 9:
                viewCongestion();
                break;
            case 10:
                spawnEmergencyVehicle();
                break;
            case 11:
                changeWeather();
                break;
            case 12:
                generateReport();
                break;
            case 13:
                adjustSettings();
                break;
            case 14:
                viewGraphInfo();
                break;
            case 0:
                exit();
                break;
            default:
                System.out.println("\n⚠ Invalid choice! Please try again.");
        }
    }

    private void initializeCity() {
        System.out.println("\n🏙 Initializing city network...");
        simulation.initializeCityNetwork();
        System.out.println("✓ City network initialized successfully!");
        System.out.println("  - Intersections: " + simulation.getCityGraph().getIntersectionCount());
        System.out.println("  - Roads: " + simulation.getCityGraph().getRoadCount());
    }

    private void startSimulation() {
        System.out.println("\n▶ Starting simulation...");
        simulation.start();
        System.out.println("✓ Simulation started!");
    }

    private void pauseSimulation() {
        System.out.println("\n⏸ Pausing simulation...");
        simulation.pause();
        System.out.println("✓ Simulation paused.");
    }

    private void runSteps() {
        System.out.print("\nEnter number of steps to run: ");
        int steps = getChoice();
        scanner.nextLine();

        System.out.println("\n⚡ Running " + steps + " simulation steps...");
        for (int i = 0; i < steps; i++) {
            simulation.step();
            if ((i + 1) % 10 == 0) {
                System.out.println("  Step " + (i + 1) + "/" + steps + " completed.");
            }
        }
        System.out.println("✓ Simulation steps completed!");
        viewStatistics();
    }

    private void resetSimulation() {
        System.out.println("\n🔄 Resetting simulation...");
        simulation.reset();
        System.out.println("✓ Simulation reset complete.");
    }

    private void viewCityMap() {
        System.out.println("\n🗺 CITY MAP:");
        visualizer.drawCityMap(simulation);
    }

    private void viewVehicles() {
        System.out.println("\n🚗 ACTIVE VEHICLES:");
        reporter.printVehicleList(simulation.getVehicles());
    }

    private void viewStatistics() {
        System.out.println("\n📊 TRAFFIC STATISTICS:");
        reporter.printStatistics(simulation);
    }

    private void viewCongestion() {
        System.out.println("\n🚦 CONGESTION REPORT:");
        reporter.printCongestionReport(simulation.getCongestionManager());
    }

    private void spawnEmergencyVehicle() {
        LinkedList<Intersection> intersections = simulation.getCityGraph().getAllIntersections();
        if (intersections.size() < 2) {
            System.out.println("\n⚠ Not enough intersections to spawn vehicle!");
            return;
        }

        Intersection start = intersections.get(0);
        Intersection dest = intersections.get(intersections.size() - 1);

        String id = "EMG" + simulation.getTotalVehiclesSpawned();
        Vehicle emergency = new Vehicle(id, Vehicle.VehicleType.EMERGENCY, start, dest);

        LinkedList<Intersection> route = algorithms.DijkstraAlgorithm.findShortestPath(
                simulation.getCityGraph(), start.getId(), dest.getId());
        emergency.updateRoute(route);

        simulation.getVehicles().put(id, emergency);
        simulation.getEmergencyManager().registerEmergencyVehicle(emergency);

        System.out.println("\n🚨 Emergency vehicle spawned!");
        System.out.println("  ID: " + id);
        System.out.println("  From: " + start.getName());
        System.out.println("  To: " + dest.getName());
    }

    private void changeWeather() {
        System.out.println("\n🌤 WEATHER OPTIONS:");
        System.out.println("  1. CLEAR");
        System.out.println("  2. RAIN");
        System.out.println("  3. SNOW");
        System.out.println("  4. FOG");
        System.out.print("\nSelect weather: ");

        int weatherChoice = getChoice();
        scanner.nextLine();

        WeatherSimulator.WeatherCondition weather = WeatherSimulator.WeatherCondition.CLEAR;
        switch (weatherChoice) {
            case 1:
                weather = WeatherSimulator.WeatherCondition.CLEAR;
                break;
            case 2:
                weather = WeatherSimulator.WeatherCondition.RAIN;
                break;
            case 3:
                weather = WeatherSimulator.WeatherCondition.SNOW;
                break;
            case 4:
                weather = WeatherSimulator.WeatherCondition.FOG;
                break;
        }

        simulation.getWeatherSimulator().setCurrentWeather(weather);
        System.out.println("✓ Weather changed to: " + weather);
    }

    private void generateReport() {
        System.out.println("\n📋 GENERATING TRAFFIC ANALYSIS REPORT...\n");
        String report = simulation.getAnalyzer().generateReport();
        System.out.println(report);
    }

    private void adjustSettings() {
        System.out.println("\n⚙ SIMULATION SETTINGS:");
        System.out.println("  Current Max Vehicles: " + simulation.getMaxVehicles());
        System.out.println("  Current Spawn Rate: " + simulation.getVehicleSpawnRate());

        System.out.print("\nEnter new max vehicles (or -1 to skip): ");
        int maxVehicles = getChoice();
        scanner.nextLine();
        if (maxVehicles > 0) {
            simulation.setMaxVehicles(maxVehicles);
            System.out.println("✓ Max vehicles updated to: " + maxVehicles);
        }

        System.out.print("Enter new spawn rate 0-1 (or -1 to skip): ");
        try {
            double spawnRate = Double.parseDouble(scanner.nextLine());
            if (spawnRate >= 0 && spawnRate <= 1) {
                simulation.setVehicleSpawnRate(spawnRate);
                System.out.println("✓ Spawn rate updated to: " + spawnRate);
            }
        } catch (Exception e) {
            System.out.println("  Skipped spawn rate update.");
        }
    }

    private void viewGraphInfo() {
        System.out.println("\n📊 GRAPH INFORMATION:");
        System.out.println(simulation.getCityGraph().toString());
    }

    private void exit() {
        System.out.println("\n👋 Thank you for using Smart City Traffic Management System!");
        System.out.println("   Goodbye!\n");
        running = false;
    }

    
    public static void main(String[] args) {
        ConsoleInterface console = new ConsoleInterface();
        console.run();
    }
}
