package console;

import simulation.*;
import models.*;
import datastructures.*;


public class ConsoleReporter {

    
    public void printVehicleList(CustomHashMap<String, Vehicle> vehicles) {
        if (vehicles.isEmpty()) {
            System.out.println("  No active vehicles.");
            return;
        }

        System.out.println("  ┌────────┬───────────┬─────────────────┬─────────────────┬──────────┐");
        System.out.println("  │   ID   │   Type    │     Current     │   Destination   │ Progress │");
        System.out.println("  ├────────┼───────────┼─────────────────┼─────────────────┼──────────┤");

        LinkedList<String> vehicleIds = vehicles.keys();
        LinkedList.Iterator<String> iterator = vehicleIds.iterator();

        while (iterator.hasNext()) {
            String id = iterator.next();
            Vehicle vehicle = vehicles.get(id);

            String type = vehicle.getType().toString();
            String current = truncate(vehicle.getCurrentIntersection().getName(), 15);
            String dest = truncate(vehicle.getDestination().getName(), 15);
            int progress = vehicle.getRouteProgress();

            System.out.printf("  │ %-6s │ %-9s │ %-15s │ %-15s │ %3d%%     │\n",
                    id, type, current, dest, progress);
        }

        System.out.println("  └────────┴───────────┴─────────────────┴─────────────────┴──────────┘");
        System.out.println("  Total Vehicles: " + vehicles.size());
    }

    
    public void printStatistics(TrafficSimulation simulation) {
        System.out.println("  ╔══════════════════════════════════════════════════╗");
        System.out.println("  ║         TRAFFIC STATISTICS SUMMARY               ║");
        System.out.println("  ╠══════════════════════════════════════════════════╣");

        int timeStep = simulation.getCurrentTimeStep();
        int activeVehicles = simulation.getVehicles().size();
        int totalSpawned = simulation.getTotalVehiclesSpawned();
        int emergencyVehicles = simulation.getEmergencyManager().getEmergencyVehicleCount();
        int congestionLevel = simulation.getCongestionManager().getCongestionLevel();

        System.out.printf("  ║  Simulation Time:        %-10d steps       ║\n", timeStep);
        System.out.printf("  ║  Active Vehicles:        %-10d             ║\n", activeVehicles);
        System.out.printf("  ║  Total Spawned:          %-10d             ║\n", totalSpawned);
        System.out.printf("  ║  Emergency Vehicles:     %-10d             ║\n", emergencyVehicles);
        System.out.printf("  ║  Congestion Level:       %-10d%%            ║\n", congestionLevel);

        WeatherSimulator weather = simulation.getWeatherSimulator();
        System.out.printf("  ║  Weather:                %-25s║\n", weather.getWeatherDescription());
        System.out.printf("  ║  Time of Day:            %-25s║\n", weather.getTimeDescription());

        System.out.println("  ╚══════════════════════════════════════════════════╝");

        
        TrafficAnalyzer analyzer = simulation.getAnalyzer();
        if (analyzer.getTotalVehiclesProcessed() > 0) {
            System.out.println("\n  ╔══════════════════════════════════════════════════╗");
            System.out.println("  ║         PERFORMANCE METRICS                      ║");
            System.out.println("  ╠══════════════════════════════════════════════════╣");
            System.out.printf("  ║  Vehicles Completed:     %-10d             ║\n",
                    analyzer.getTotalVehiclesProcessed());
            System.out.printf("  ║  Average Speed:          %-10.2f km/h       ║\n",
                    analyzer.getAverageSpeed());
            System.out.printf("  ║  Peak Congestion:        %-10d%%            ║\n",
                    analyzer.getPeakCongestionLevel());
            System.out.println("  ╚══════════════════════════════════════════════════╝");
        }
    }

    
    public void printCongestionReport(CongestionManager manager) {
        LinkedList<Road> congestedRoads = manager.getCongestedRoads();
        int overallCongestion = manager.getCongestionLevel();

        System.out.println("  Overall Congestion Level: " + overallCongestion + "%");

        if (congestedRoads.isEmpty()) {
            System.out.println("  ✓ No congested roads detected.");
            return;
        }

        System.out.println("\n  Congested Roads:");
        System.out.println("  ┌─────────────────────────────────────┬──────────┐");
        System.out.println("  │              Road Name              │   Load   │");
        System.out.println("  ├─────────────────────────────────────┼──────────┤");

        LinkedList.Iterator<Road> iterator = congestedRoads.iterator();
        while (iterator.hasNext()) {
            Road road = iterator.next();
            String name = truncate(road.getName(), 35);
            int load = road.getTrafficLoad();

            System.out.printf("  │ %-35s │   %3d%%   │\n", name, load);
        }

        System.out.println("  └─────────────────────────────────────┴──────────┘");
        System.out.println("  Total Congested Roads: " + congestedRoads.size());
    }

    
    private String truncate(String str, int maxLength) {
        if (str.length() <= maxLength) {
            return str;
        }
        return str.substring(0, maxLength - 3) + "...";
    }
}
