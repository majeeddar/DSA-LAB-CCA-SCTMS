package simulation;

import datastructures.*;
import models.*;
import algorithms.*;

/**
 * Main traffic simulation engine
 * Coordinates all components and manages simulation state
 */
public class TrafficSimulation {
    private Graph cityGraph;
    private CustomHashMap<String, Vehicle> vehicles;
    private CongestionManager congestionManager;
    private EmergencyVehicleManager emergencyManager;
    private WeatherSimulator weatherSimulator;
    private TrafficAnalyzer analyzer;

    private boolean isRunning;
    private int currentTimeStep;
    private int totalVehiclesSpawned;

    // Simulation settings
    private int maxVehicles;
    private double vehicleSpawnRate;
    private int simulationSpeed;

    public TrafficSimulation() {
        this.cityGraph = new Graph();
        this.vehicles = new CustomHashMap<>();
        this.congestionManager = new CongestionManager(this);
        this.emergencyManager = new EmergencyVehicleManager(this);
        this.weatherSimulator = new WeatherSimulator();
        this.analyzer = new TrafficAnalyzer();

        this.isRunning = false;
        this.currentTimeStep = 0;
        this.totalVehiclesSpawned = 0;
        this.maxVehicles = 100;
        this.vehicleSpawnRate = 0.3;
        this.simulationSpeed = 1;
    }

    /**
     * Initialize the city network
     */
    public void initializeCityNetwork() {
        // Create a sample city with 20 intersections in a grid
        int gridSize = 5;
        for (int i = 0; i < gridSize; i++) {
            for (int j = 0; j < gridSize; j++) {
                String id = "I" + (i * gridSize + j);
                String name = "Intersection " + (i * gridSize + j);
                double x = j * 150;
                double y = i * 150;
                Intersection intersection = new Intersection(id, name, x, y);
                cityGraph.addIntersection(intersection);
            }
        }

        // Create roads connecting intersections
        for (int i = 0; i < gridSize; i++) {
            for (int j = 0; j < gridSize; j++) {
                Intersection current = cityGraph.getIntersection("I" + (i * gridSize + j));

                // Connect to right neighbor
                if (j < gridSize - 1) {
                    Intersection right = cityGraph.getIntersection("I" + (i * gridSize + (j + 1)));
                    Road roadRight = new Road(current, right, 1.5, 60);
                    Road roadLeft = new Road(right, current, 1.5, 60);
                    cityGraph.addRoad(roadRight);
                    cityGraph.addRoad(roadLeft);
                }

                // Connect to bottom neighbor
                if (i < gridSize - 1) {
                    Intersection bottom = cityGraph.getIntersection("I" + ((i + 1) * gridSize + j));
                    Road roadDown = new Road(current, bottom, 1.5, 60);
                    Road roadUp = new Road(bottom, current, 1.5, 60);
                    cityGraph.addRoad(roadDown);
                    cityGraph.addRoad(roadUp);
                }
            }
        }
    }

    /**
     * Start the simulation
     */
    public void start() {
        if (cityGraph.getIntersectionCount() == 0) {
            initializeCityNetwork();
        }
        isRunning = true;
    }

    /**
     * Pause the simulation
     */
    public void pause() {
        isRunning = false;
    }

    /**
     * Reset the simulation
     */
    public void reset() {
        isRunning = false;
        currentTimeStep = 0;
        totalVehiclesSpawned = 0;

        // Clear all vehicles
        vehicles.clear();

        // Reset traffic on roads
        LinkedList<String> intersectionIds = cityGraph.getAllIntersectionIds();
        LinkedList.Iterator<String> idIterator = intersectionIds.iterator();
        while (idIterator.hasNext()) {
            String id = idIterator.next();
            LinkedList<Road> roads = cityGraph.getNeighbors(id);
            LinkedList.Iterator<Road> roadIterator = roads.iterator();
            while (roadIterator.hasNext()) {
                Road road = roadIterator.next();
                road.setCurrentVehicles(0);
            }
        }

        // Reset analyzer
        analyzer.reset();
    }

    /**
     * Execute one simulation step
     */
    public void step() {
        if (!isRunning)
            return;

        currentTimeStep++;

        // Spawn new vehicles
        spawnVehicles();

        // Move all vehicles
        moveVehicles();

        // Update traffic lights
        updateTrafficLights();

        // Check for congestion
        congestionManager.checkCongestion();

        // Handle emergency vehicles
        emergencyManager.update();

        // Collect analytics data
        analyzer.collectData(this);
    }

    /**
     * Spawn vehicles based on spawn rate
     */
    private void spawnVehicles() {
        if (vehicles.size() >= maxVehicles) {
            return;
        }

        // Spawn probability
        if (Math.random() < vehicleSpawnRate) {
            // Get random start and destination
            LinkedList<Intersection> allIntersections = cityGraph.getAllIntersections();
            if (allIntersections.size() < 2)
                return;

            int startIndex = (int) (Math.random() * allIntersections.size());
            int destIndex = (int) (Math.random() * allIntersections.size());

            // Ensure different start and destination
            while (startIndex == destIndex) {
                destIndex = (int) (Math.random() * allIntersections.size());
            }

            Intersection start = allIntersections.get(startIndex);
            Intersection dest = allIntersections.get(destIndex);

            // Determine vehicle type (10% emergency)
            Vehicle.VehicleType type = Math.random() < 0.1 ? Vehicle.VehicleType.EMERGENCY
                    : Vehicle.VehicleType.REGULAR;

            String vehicleId = "V" + totalVehiclesSpawned++;
            Vehicle vehicle = new Vehicle(vehicleId, type, start, dest);

            // Calculate initial route
            LinkedList<Intersection> route = DijkstraAlgorithm.findShortestPath(
                    cityGraph, start.getId(), dest.getId());
            vehicle.updateRoute(route);

            vehicles.put(vehicleId, vehicle);

            // Register emergency vehicles
            if (type == Vehicle.VehicleType.EMERGENCY) {
                emergencyManager.registerEmergencyVehicle(vehicle);
            }
        }
    }

    /**
     * Move all vehicles
     */
    private void moveVehicles() {
        LinkedList<String> vehicleIds = vehicles.keys();
        LinkedList<String> toRemove = new LinkedList<>();

        LinkedList.Iterator<String> iterator = vehicleIds.iterator();
        while (iterator.hasNext()) {
            String id = iterator.next();
            Vehicle vehicle = vehicles.get(id);

            // Check if can move (traffic light)
            Intersection current = vehicle.getCurrentIntersection();
            Intersection next = vehicle.getNextIntersection();

            if (next != null) {
                TrafficLight light = current.getTrafficLight();

                // Emergency vehicles override lights
                if (vehicle.isEmergency() || light.canPass()) {
                    // Update road traffic
                    Road road = cityGraph.getRoad(current.getId(), next.getId());
                    if (road != null) {
                        road.removeVehicle(); // Remove from previous road
                    }

                    // Move vehicle
                    vehicle.move();
                    vehicle.updateTime(1); // 1 minute per step

                    // Add to new road
                    if (!vehicle.hasArrived()) {
                        Intersection newNext = vehicle.getNextIntersection();
                        if (newNext != null) {
                            Road newRoad = cityGraph.getRoad(vehicle.getCurrentIntersection().getId(),
                                    newNext.getId());
                            if (newRoad != null) {
                                newRoad.addVehicle();
                            }
                        }
                    }
                }
            }

            // Remove arrived vehicles
            if (vehicle.hasArrived()) {
                toRemove.add(id);
            }
        }

        // Remove arrived vehicles
        LinkedList.Iterator<String> removeIterator = toRemove.iterator();
        while (removeIterator.hasNext()) {
            String id = removeIterator.next();
            Vehicle v = vehicles.get(id);
            if (v.isEmergency()) {
                emergencyManager.removeEmergencyVehicle(v);
            }
            vehicles.remove(id);
        }
    }

    /**
     * Update all traffic lights
     */
    private void updateTrafficLights() {
        LinkedList<Intersection> intersections = cityGraph.getAllIntersections();
        LinkedList.Iterator<Intersection> iterator = intersections.iterator();

        while (iterator.hasNext()) {
            Intersection intersection = iterator.next();
            TrafficLight light = intersection.getTrafficLight();

            // Cycle the light
            light.cycle();

            // Optimize timing based on local traffic
            int congestion = CongestionAlgorithm.calculateIntersectionCongestion(
                    cityGraph, intersection.getId());
            light.optimizeTiming(congestion);
        }
    }

    // Getters and setters
    public Graph getCityGraph() {
        return cityGraph;
    }

    public CustomHashMap<String, Vehicle> getVehicles() {
        return vehicles;
    }

    public CongestionManager getCongestionManager() {
        return congestionManager;
    }

    public EmergencyVehicleManager getEmergencyManager() {
        return emergencyManager;
    }

    public WeatherSimulator getWeatherSimulator() {
        return weatherSimulator;
    }

    public TrafficAnalyzer getAnalyzer() {
        return analyzer;
    }

    public boolean isRunning() {
        return isRunning;
    }

    public int getCurrentTimeStep() {
        return currentTimeStep;
    }

    public int getMaxVehicles() {
        return maxVehicles;
    }

    public void setMaxVehicles(int maxVehicles) {
        this.maxVehicles = maxVehicles;
    }

    public double getVehicleSpawnRate() {
        return vehicleSpawnRate;
    }

    public void setVehicleSpawnRate(double vehicleSpawnRate) {
        this.vehicleSpawnRate = vehicleSpawnRate;
    }

    public int getSimulationSpeed() {
        return simulationSpeed;
    }

    public void setSimulationSpeed(int simulationSpeed) {
        this.simulationSpeed = simulationSpeed;
    }

    public int getTotalVehiclesSpawned() {
        return totalVehiclesSpawned;
    }
}
