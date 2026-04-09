package models;

/**
 * Represents a road segment between two intersections (graph edge)
 */
public class Road {
    private Intersection source;
    private Intersection destination;
    private double length; // in kilometers
    private int speedLimit; // km/h
    private int capacity; // maximum vehicles
    private int currentVehicles; // current number of vehicles
    private String name;

    public Road(Intersection source, Intersection destination, double length, int speedLimit) {
        this.source = source;
        this.destination = destination;
        this.length = length;
        this.speedLimit = speedLimit;
        this.capacity = (int) (length * 20); // Assume 20 vehicles per km capacity
        this.currentVehicles = 0;
        this.name = source.getName() + " -> " + destination.getName();
    }

    public Road(Intersection source, Intersection destination) {
        this(source, destination, source.distanceTo(destination) / 100.0, 60);
    }

    /**
     * Get current traffic load percentage (0-100)
     */
    public int getTrafficLoad() {
        if (capacity == 0)
            return 0;
        return (int) ((double) currentVehicles / capacity * 100);
    }

    /**
     * Update traffic load - add a vehicle
     */
    public boolean addVehicle() {
        if (currentVehicles < capacity) {
            currentVehicles++;
            return true;
        }
        return false;
    }

    /**
     * Update traffic load - remove a vehicle
     */
    public boolean removeVehicle() {
        if (currentVehicles > 0) {
            currentVehicles--;
            return true;
        }
        return false;
    }

    /**
     * Check if road is congested
     */
    public boolean isCongested() {
        return getTrafficLoad() > 75;
    }

    /**
     * Get effective speed based on traffic
     */
    public double getEffectiveSpeed() {
        int load = getTrafficLoad();
        if (load > 90)
            return speedLimit * 0.3;
        if (load > 75)
            return speedLimit * 0.5;
        if (load > 50)
            return speedLimit * 0.7;
        return speedLimit;
    }

    /**
     * Get travel time in minutes
     */
    public double getTravelTime() {
        double effectiveSpeed = getEffectiveSpeed();
        if (effectiveSpeed == 0)
            return Double.MAX_VALUE;
        return (length / effectiveSpeed) * 60; // Convert to minutes
    }

    /**
     * Get weight for pathfinding (considers both distance and traffic)
     */
    public double getWeight() {
        // Weight is based on travel time
        return getTravelTime();
    }

    // Getters and setters
    public Intersection getSource() {
        return source;
    }

    public Intersection getDestination() {
        return destination;
    }

    public double getLength() {
        return length;
    }

    public void setLength(double length) {
        this.length = length;
        this.capacity = (int) (length * 20);
    }

    public int getSpeedLimit() {
        return speedLimit;
    }

    public void setSpeedLimit(int speedLimit) {
        this.speedLimit = speedLimit;
    }

    public int getCapacity() {
        return capacity;
    }

    public void setCapacity(int capacity) {
        this.capacity = capacity;
    }

    public int getCurrentVehicles() {
        return currentVehicles;
    }

    public void setCurrentVehicles(int currentVehicles) {
        this.currentVehicles = Math.min(currentVehicles, capacity);
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    @Override
    public String toString() {
        return "Road{" +
                "name='" + name + '\'' +
                ", length=" + String.format("%.2f", length) + "km" +
                ", speedLimit=" + speedLimit + "km/h" +
                ", load=" + getTrafficLoad() + "%" +
                ", vehicles=" + currentVehicles + "/" + capacity +
                '}';
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj)
            return true;
        if (obj == null || getClass() != obj.getClass())
            return false;
        Road road = (Road) obj;
        return source.equals(road.source) && destination.equals(road.destination);
    }

    @Override
    public int hashCode() {
        return source.hashCode() * 31 + destination.hashCode();
    }
}
