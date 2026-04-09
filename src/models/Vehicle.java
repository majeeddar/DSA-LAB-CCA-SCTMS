package models;

import datastructures.LinkedList;

/**
 * Represents a vehicle in the traffic simulation
 */
public class Vehicle {
    public enum VehicleType {
        REGULAR, EMERGENCY, BUS, TRUCK
    }

    private String id;
    private VehicleType type;
    private Intersection currentIntersection;
    private Intersection destination;
    private LinkedList<Intersection> currentRoute;
    private double speed; // km/h
    private int routeIndex;
    private boolean hasArrived;
    private double totalDistanceTraveled;
    private double totalTimeTraveled; // minutes

    public Vehicle(String id, VehicleType type, Intersection start, Intersection destination) {
        this.id = id;
        this.type = type;
        this.currentIntersection = start;
        this.destination = destination;
        this.currentRoute = new LinkedList<>();
        this.speed = type == VehicleType.EMERGENCY ? 80 : 60;
        this.routeIndex = 0;
        this.hasArrived = false;
        this.totalDistanceTraveled = 0;
        this.totalTimeTraveled = 0;
    }

    /**
     * Move vehicle to next intersection
     */
    public boolean move() {
        if (hasArrived || currentRoute.isEmpty()) {
            return false;
        }

        if (routeIndex < currentRoute.size()) {
            Intersection nextIntersection = currentRoute.get(routeIndex);

            // Update distance
            totalDistanceTraveled += currentIntersection.distanceTo(nextIntersection) / 100.0;

            currentIntersection = nextIntersection;
            routeIndex++;

            // Check if arrived
            if (currentIntersection.equals(destination)) {
                hasArrived = true;
                return true;
            }
            return true;
        }
        return false;
    }

    /**
     * Update route
     */
    public void updateRoute(LinkedList<Intersection> newRoute) {
        if (newRoute == null || newRoute.isEmpty()) {
            return;
        }
        this.currentRoute = newRoute;
        this.routeIndex = 0;
    }

    /**
     * Get next intersection in route
     */
    public Intersection getNextIntersection() {
        if (routeIndex < currentRoute.size()) {
            return currentRoute.get(routeIndex);
        }
        return null;
    }

    /**
     * Get remaining distance to destination
     */
    public double getRemainingDistance() {
        double distance = 0;
        for (int i = routeIndex; i < currentRoute.size() - 1; i++) {
            Intersection curr = currentRoute.get(i);
            Intersection next = currentRoute.get(i + 1);
            distance += curr.distanceTo(next) / 100.0;
        }
        return distance;
    }

    /**
     * Get estimated time of arrival (minutes)
     */
    public double getETA() {
        if (hasArrived)
            return 0;
        double remainingDistance = getRemainingDistance();
        return (remainingDistance / speed) * 60;
    }

    /**
     * Check if this is an emergency vehicle
     */
    public boolean isEmergency() {
        return type == VehicleType.EMERGENCY;
    }

    /**
     * Update total time traveled
     */
    public void updateTime(double minutes) {
        totalTimeTraveled += minutes;
    }

    // Getters and setters
    public String getId() {
        return id;
    }

    public VehicleType getType() {
        return type;
    }

    public Intersection getCurrentIntersection() {
        return currentIntersection;
    }

    public void setCurrentIntersection(Intersection currentIntersection) {
        this.currentIntersection = currentIntersection;
    }

    public Intersection getDestination() {
        return destination;
    }

    public void setDestination(Intersection destination) {
        this.destination = destination;
        this.hasArrived = false;
    }

    public LinkedList<Intersection> getCurrentRoute() {
        return currentRoute;
    }

    public double getSpeed() {
        return speed;
    }

    public void setSpeed(double speed) {
        this.speed = speed;
    }

    public boolean hasArrived() {
        return hasArrived;
    }

    public double getTotalDistanceTraveled() {
        return totalDistanceTraveled;
    }

    public double getTotalTimeTraveled() {
        return totalTimeTraveled;
    }

    public int getRouteProgress() {
        if (currentRoute.isEmpty())
            return 0;
        return (int) ((double) routeIndex / currentRoute.size() * 100);
    }

    @Override
    public String toString() {
        return "Vehicle{" +
                "id='" + id + '\'' +
                ", type=" + type +
                ", current=" + currentIntersection.getName() +
                ", destination=" + destination.getName() +
                ", progress=" + getRouteProgress() + "%" +
                ", arrived=" + hasArrived +
                '}';
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj)
            return true;
        if (obj == null || getClass() != obj.getClass())
            return false;
        Vehicle vehicle = (Vehicle) obj;
        return id.equals(vehicle.id);
    }

    @Override
    public int hashCode() {
        return id.hashCode();
    }
}
