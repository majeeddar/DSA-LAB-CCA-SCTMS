package models;

/**
 * Represents an intersection in the city (graph node)
 */
public class Intersection {
    private String id;
    private String name;
    private double x; // X coordinate
    private double y; // Y coordinate
    private TrafficLight trafficLight;

    public Intersection(String id, String name, double x, double y) {
        this.id = id;
        this.name = name;
        this.x = x;
        this.y = y;
        this.trafficLight = new TrafficLight(id);
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public double getX() {
        return x;
    }

    public void setX(double x) {
        this.x = x;
    }

    public double getY() {
        return y;
    }

    public void setY(double y) {
        this.y = y;
    }

    public TrafficLight getTrafficLight() {
        return trafficLight;
    }

    public void setTrafficLight(TrafficLight trafficLight) {
        this.trafficLight = trafficLight;
    }

    /**
     * Calculate Euclidean distance to another intersection
     */
    public double distanceTo(Intersection other) {
        double dx = this.x - other.x;
        double dy = this.y - other.y;
        return Math.sqrt(dx * dx + dy * dy);
    }

    @Override
    public String toString() {
        return "Intersection{" +
                "id='" + id + '\'' +
                ", name='" + name + '\'' +
                ", coordinates=(" + x + ", " + y + ")" +
                ", trafficLight=" + trafficLight.getState() +
                '}';
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Intersection that = (Intersection) obj;
        return id.equals(that.id);
    }

    @Override
    public int hashCode() {
        return id.hashCode();
    }
}
