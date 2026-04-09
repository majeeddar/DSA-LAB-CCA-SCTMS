package simulation;

import datastructures.*;
import models.*;

/**
 * Collects and analyzes traffic pattern data
 */
public class TrafficAnalyzer {
    private LinkedList<DataPoint> historicalData;
    private int totalVehiclesProcessed;
    private double totalDistanceTraveled;
    private double totalTimeTraveled;
    private int peakCongestionLevel;
    private CustomHashMap<String, Integer> roadUsageCount;

    private static class DataPoint {
        int timeStep;
        int activeVehicles;
        int congestionLevel;
        int emergencyVehicles;

        DataPoint(int timeStep, int activeVehicles, int congestionLevel, int emergencyVehicles) {
            this.timeStep = timeStep;
            this.activeVehicles = activeVehicles;
            this.congestionLevel = congestionLevel;
            this.emergencyVehicles = emergencyVehicles;
        }
    }

    public TrafficAnalyzer() {
        this.historicalData = new LinkedList<>();
        this.totalVehiclesProcessed = 0;
        this.totalDistanceTraveled = 0;
        this.totalTimeTraveled = 0;
        this.peakCongestionLevel = 0;
        this.roadUsageCount = new CustomHashMap<>();
    }

    /**
     * Collect data during simulation
     */
    public void collectData(TrafficSimulation simulation) {
        int timeStep = simulation.getCurrentTimeStep();
        int activeVehicles = simulation.getVehicles().size();
        int congestionLevel = simulation.getCongestionManager().getCongestionLevel();
        int emergencyVehicles = simulation.getEmergencyManager().getEmergencyVehicleCount();

        DataPoint dataPoint = new DataPoint(timeStep, activeVehicles, congestionLevel, emergencyVehicles);
        historicalData.add(dataPoint);

        // Update peak congestion
        if (congestionLevel > peakCongestionLevel) {
            peakCongestionLevel = congestionLevel;
        }

        // Collect vehicle data
        CustomHashMap<String, Vehicle> vehicles = simulation.getVehicles();
        LinkedList<String> vehicleIds = vehicles.keys();
        LinkedList.Iterator<String> iterator = vehicleIds.iterator();

        while (iterator.hasNext()) {
            String id = iterator.next();
            Vehicle vehicle = vehicles.get(id);

            if (vehicle.hasArrived()) {
                totalVehiclesProcessed++;
                totalDistanceTraveled += vehicle.getTotalDistanceTraveled();
                totalTimeTraveled += vehicle.getTotalTimeTraveled();
            }
        }
    }

    /**
     * Generate traffic report
     */
    public String generateReport() {
        StringBuilder report = new StringBuilder();
        report.append("=== TRAFFIC ANALYSIS REPORT ===\n\n");

        report.append("Total Data Points: ").append(historicalData.size()).append("\n");
        report.append("Total Vehicles Processed: ").append(totalVehiclesProcessed).append("\n");

        if (totalVehiclesProcessed > 0) {
            double avgDistance = totalDistanceTraveled / totalVehiclesProcessed;
            double avgTime = totalTimeTraveled / totalVehiclesProcessed;
            report.append("Average Distance Traveled: ").append(String.format("%.2f", avgDistance)).append(" km\n");
            report.append("Average Travel Time: ").append(String.format("%.2f", avgTime)).append(" minutes\n");
        }

        report.append("Peak Congestion Level: ").append(peakCongestionLevel).append("%\n");

        // Calculate average congestion and emergency vehicle activity
        if (!historicalData.isEmpty()) {
            int totalCongestion = 0;
            int totalEmergencyVehicles = 0;
            int maxEmergencyVehicles = 0;

            LinkedList.Iterator<DataPoint> iterator = historicalData.iterator();
            while (iterator.hasNext()) {
                DataPoint dp = iterator.next();
                totalCongestion += dp.congestionLevel;
                totalEmergencyVehicles += dp.emergencyVehicles;
                if (dp.emergencyVehicles > maxEmergencyVehicles) {
                    maxEmergencyVehicles = dp.emergencyVehicles;
                }
            }

            double avgCongestion = (double) totalCongestion / historicalData.size();
            double avgEmergencyVehicles = (double) totalEmergencyVehicles / historicalData.size();

            report.append("Average Congestion Level: ").append(String.format("%.2f", avgCongestion)).append("%\n");
            report.append("\n--- Emergency Vehicle Statistics ---\n");
            report.append("Average Emergency Vehicles Active: ").append(String.format("%.2f", avgEmergencyVehicles))
                    .append("\n");
            report.append("Peak Emergency Vehicles: ").append(maxEmergencyVehicles).append("\n");
        }

        report.append("\n=== END OF REPORT ===\n");
        return report.toString();
    }

    /**
     * Get peak hours data
     */
    public LinkedList<Integer> getPeakHours() {
        LinkedList<Integer> peakHours = new LinkedList<>();

        // Analyze when most vehicles were active
        int maxVehicles = 0;
        LinkedList.Iterator<DataPoint> iterator = historicalData.iterator();
        while (iterator.hasNext()) {
            DataPoint dp = iterator.next();
            if (dp.activeVehicles > maxVehicles) {
                maxVehicles = dp.activeVehicles;
            }
        }

        // Find time steps with high activity
        iterator = historicalData.iterator();
        while (iterator.hasNext()) {
            DataPoint dp = iterator.next();
            if (dp.activeVehicles >= maxVehicles * 0.8) {
                peakHours.add(dp.timeStep);
            }
        }

        return peakHours;
    }

    /**
     * Reset analyzer
     */
    public void reset() {
        historicalData.clear();
        totalVehiclesProcessed = 0;
        totalDistanceTraveled = 0;
        totalTimeTraveled = 0;
        peakCongestionLevel = 0;
        roadUsageCount.clear();
    }

    // Getters
    public int getTotalVehiclesProcessed() {
        return totalVehiclesProcessed;
    }

    public double getAverageSpeed() {
        if (totalTimeTraveled == 0)
            return 0;
        return totalDistanceTraveled / (totalTimeTraveled / 60.0);
    }

    public int getPeakCongestionLevel() {
        return peakCongestionLevel;
    }

    public LinkedList<DataPoint> getHistoricalData() {
        return historicalData;
    }
}
