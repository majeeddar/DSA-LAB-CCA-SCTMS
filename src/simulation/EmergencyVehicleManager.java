package simulation;

import datastructures.*;
import models.*;
import algorithms.*;

/**
 * Manages emergency vehicles with priority routing
 */
public class EmergencyVehicleManager {
    private TrafficSimulation simulation;
    private LinkedList<Vehicle> emergencyVehicles;

    public EmergencyVehicleManager(TrafficSimulation simulation) {
        this.simulation = simulation;
        this.emergencyVehicles = new LinkedList<>();
    }

    /**
     * Register an emergency vehicle
     */
    public void registerEmergencyVehicle(Vehicle vehicle) {
        if (vehicle.isEmergency() && !emergencyVehicles.find(vehicle).equals(vehicle)) {
            emergencyVehicles.add(vehicle);
        }
    }

    /**
     * Remove an emergency vehicle
     */
    public void removeEmergencyVehicle(Vehicle vehicle) {
        emergencyVehicles.remove(vehicle);
    }

    /**
     * Update emergency vehicle priorities
     */
    public void update() {
        LinkedList.Iterator<Vehicle> iterator = emergencyVehicles.iterator();

        while (iterator.hasNext()) {
            Vehicle emergencyVehicle = iterator.next();

            // Clear path for emergency vehicle
            clearPath(emergencyVehicle);

            // Use A* for fastest routing
            recalculateRoute(emergencyVehicle);
        }
    }

    /**
     * Clear path by forcing traffic lights to green
     */
    private void clearPath(Vehicle vehicle) {
        Intersection currentIntersection = vehicle.getCurrentIntersection();
        Intersection nextIntersection = vehicle.getNextIntersection();

        if (currentIntersection != null) {
            TrafficLight light = currentIntersection.getTrafficLight();
            TrafficLightOptimizer.optimizeForEmergency(light);
        }

        if (nextIntersection != null) {
            TrafficLight nextLight = nextIntersection.getTrafficLight();
            TrafficLightOptimizer.optimizeForEmergency(nextLight);
        }
    }

    /**
     * Recalculate route using A* for emergency vehicles
     */
    private void recalculateRoute(Vehicle vehicle) {
        Graph graph = simulation.getCityGraph();

        // Use A* for faster routing
        LinkedList<Intersection> newRoute = AStarAlgorithm.findPath(
                graph,
                vehicle.getCurrentIntersection().getId(),
                vehicle.getDestination().getId());

        if (!newRoute.isEmpty() && newRoute.size() != vehicle.getCurrentRoute().size()) {
            vehicle.updateRoute(newRoute);
        }
    }

    /**
     * Pause regular vehicles at intersection for emergency vehicle
     */
    public void pauseVehiclesAtIntersection(Intersection intersection) {
        CustomHashMap<String, Vehicle> allVehicles = simulation.getVehicles();
        LinkedList<String> vehicleIds = allVehicles.keys();
        LinkedList.Iterator<String> iterator = vehicleIds.iterator();

        while (iterator.hasNext()) {
            String id = iterator.next();
            Vehicle vehicle = allVehicles.get(id);

            // Pause regular vehicles near the intersection
            if (!vehicle.isEmergency() &&
                    vehicle.getCurrentIntersection().equals(intersection)) {
                // Vehicle will be paused automatically by red light
            }
        }
    }

    /**
     * Get count of active emergency vehicles
     */
    public int getEmergencyVehicleCount() {
        return emergencyVehicles.size();
    }

    /**
     * Get all emergency vehicles
     */
    public LinkedList<Vehicle> getEmergencyVehicles() {
        return emergencyVehicles;
    }
}
