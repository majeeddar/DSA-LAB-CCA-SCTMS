package simulation;

import datastructures.*;
import models.*;
import algorithms.*;

/**
 * Manages traffic congestion detection and rerouting
 */
public class CongestionManager {
    private TrafficSimulation simulation;
    private int congestionThreshold;
    private PriorityQueue<CongestionAlgorithm.CongestionRoad> congestedRoads;

    public CongestionManager(TrafficSimulation simulation) {
        this.simulation = simulation;
        this.congestionThreshold = 75; // 75% traffic load
        this.congestedRoads = new PriorityQueue<>();
    }

    /**
     * Check for congestion and trigger rerouting
     */
    public void checkCongestion() {
        Graph graph = simulation.getCityGraph();

        // Detect congested roads
        congestedRoads = CongestionAlgorithm.detectCongestion(graph, congestionThreshold);

        // If congestion detected, reroute vehicles
        if (!congestedRoads.isEmpty()) {
            rerouteVehicles();
        }
    }

    /**
     * Reroute vehicles away from congested roads
     */
    private void rerouteVehicles() {
        Graph graph = simulation.getCityGraph();
        CustomHashMap<String, Vehicle> vehicles = simulation.getVehicles();

        LinkedList<String> vehicleIds = vehicles.keys();
        LinkedList.Iterator<String> iterator = vehicleIds.iterator();

        while (iterator.hasNext()) {
            String id = iterator.next();
            Vehicle vehicle = vehicles.get(id);

            // Skip emergency vehicles (they have priority)
            if (vehicle.isEmergency()) {
                continue;
            }

            // Check if vehicle's route passes through congested roads
            if (isRouteAffectedByCongestion(vehicle)) {
                // Calculate alternative route
                LinkedList<Intersection> newRoute = CongestionAlgorithm.findAlternativeRoute(
                        graph,
                        vehicle.getCurrentIntersection().getId(),
                        vehicle.getDestination().getId(),
                        congestionThreshold);

                if (!newRoute.isEmpty()) {
                    vehicle.updateRoute(newRoute);
                }
            }
        }
    }

    /**
     * Check if vehicle's route is affected by congestion
     */
    private boolean isRouteAffectedByCongestion(Vehicle vehicle) {
        Graph graph = simulation.getCityGraph();
        LinkedList<Intersection> route = vehicle.getCurrentRoute();

        if (route == null || route.size() < 2) {
            return false;
        }

        for (int i = 0; i < route.size() - 1; i++) {
            Intersection current = route.get(i);
            Intersection next = route.get(i + 1);
            Road road = graph.getRoad(current.getId(), next.getId());

            if (road != null && road.getTrafficLoad() >= congestionThreshold) {
                return true;
            }
        }
        return false;
    }

    /**
     * Get list of currently congested roads
     */
    public LinkedList<Road> getCongestedRoads() {
        LinkedList<Road> roads = new LinkedList<>();
        Graph graph = simulation.getCityGraph();

        LinkedList<String> intersectionIds = graph.getAllIntersectionIds();
        LinkedList.Iterator<String> idIterator = intersectionIds.iterator();

        while (idIterator.hasNext()) {
            String id = idIterator.next();
            LinkedList<Road> neighborRoads = graph.getNeighbors(id);
            LinkedList.Iterator<Road> roadIterator = neighborRoads.iterator();

            while (roadIterator.hasNext()) {
                Road road = roadIterator.next();
                if (road.getTrafficLoad() >= congestionThreshold) {
                    roads.add(road);
                }
            }
        }

        return roads;
    }

    /**
     * Get overall congestion level
     */
    public int getCongestionLevel() {
        return CongestionAlgorithm.calculateCityCongestion(simulation.getCityGraph());
    }

    // Getters and setters
    public int getCongestionThreshold() {
        return congestionThreshold;
    }

    public void setCongestionThreshold(int congestionThreshold) {
        this.congestionThreshold = congestionThreshold;
    }
}
