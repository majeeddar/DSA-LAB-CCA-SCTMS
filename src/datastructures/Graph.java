package datastructures;

import models.Intersection;
import models.Road;


public class Graph {
    private CustomHashMap<String, Intersection> intersections;
    private CustomHashMap<String, LinkedList<Road>> adjacencyList;
    private int edgeCount;

    public Graph() {
        this.intersections = new CustomHashMap<>();
        this.adjacencyList = new CustomHashMap<>();
        this.edgeCount = 0;
    }

    
    public void addIntersection(Intersection intersection) {
        if (intersection == null) {
            throw new IllegalArgumentException("Intersection cannot be null");
        }
        String id = intersection.getId();
        if (!intersections.containsKey(id)) {
            intersections.put(id, intersection);
            adjacencyList.put(id, new LinkedList<>());
        }
    }

    
    public void addRoad(Road road) {
        if (road == null) {
            throw new IllegalArgumentException("Road cannot be null");
        }

        String sourceId = road.getSource().getId();
        String destId = road.getDestination().getId();

        
        if (!intersections.containsKey(sourceId)) {
            addIntersection(road.getSource());
        }
        if (!intersections.containsKey(destId)) {
            addIntersection(road.getDestination());
        }

        
        LinkedList<Road> roads = adjacencyList.get(sourceId);
        if (roads == null) {
            roads = new LinkedList<>();
            adjacencyList.put(sourceId, roads);
        }
        roads.add(road);
        edgeCount++;
    }

    
    public Intersection getIntersection(String id) {
        return intersections.get(id);
    }

    
    public LinkedList<Road> getNeighbors(String intersectionId) {
        LinkedList<Road> roads = adjacencyList.get(intersectionId);
        return roads != null ? roads : new LinkedList<>();
    }

    
    public Road getRoad(String sourceId, String destId) {
        LinkedList<Road> roads = adjacencyList.get(sourceId);
        if (roads == null) {
            return null;
        }

        LinkedList.Iterator<Road> iterator = roads.iterator();
        while (iterator.hasNext()) {
            Road road = iterator.next();
            if (road.getDestination().getId().equals(destId)) {
                return road;
            }
        }
        return null;
    }

    
    public boolean removeIntersection(String id) {
        if (!intersections.containsKey(id)) {
            return false;
        }

        
        LinkedList<String> keys = adjacencyList.keys();
        LinkedList.Iterator<String> keyIterator = keys.iterator();
        while (keyIterator.hasNext()) {
            String key = keyIterator.next();
            LinkedList<Road> roads = adjacencyList.get(key);
            LinkedList.Iterator<Road> roadIterator = roads.iterator();

            LinkedList<Road> toRemove = new LinkedList<>();
            while (roadIterator.hasNext()) {
                Road road = roadIterator.next();
                if (road.getDestination().getId().equals(id) || road.getSource().getId().equals(id)) {
                    toRemove.add(road);
                }
            }

            LinkedList.Iterator<Road> removeIterator = toRemove.iterator();
            while (removeIterator.hasNext()) {
                roads.remove(removeIterator.next());
                edgeCount--;
            }
        }

        adjacencyList.remove(id);
        intersections.remove(id);
        return true;
    }

    
    public boolean removeRoad(String sourceId, String destId) {
        LinkedList<Road> roads = adjacencyList.get(sourceId);
        if (roads == null) {
            return false;
        }

        Road roadToRemove = null;
        LinkedList.Iterator<Road> iterator = roads.iterator();
        while (iterator.hasNext()) {
            Road road = iterator.next();
            if (road.getDestination().getId().equals(destId)) {
                roadToRemove = road;
                break;
            }
        }

        if (roadToRemove != null) {
            roads.remove(roadToRemove);
            edgeCount--;
            return true;
        }
        return false;
    }

    
    public LinkedList<Intersection> getAllIntersections() {
        return intersections.values();
    }

    
    public LinkedList<String> getAllIntersectionIds() {
        return intersections.keys();
    }

    
    public int getIntersectionCount() {
        return intersections.size();
    }

    
    public int getRoadCount() {
        return edgeCount;
    }

    
    public boolean hasIntersection(String id) {
        return intersections.containsKey(id);
    }

    
    public boolean hasRoad(String sourceId, String destId) {
        return getRoad(sourceId, destId) != null;
    }

    /**
     * Clear the entire graph
     */
    public void clear() {
        intersections.clear();
        adjacencyList.clear();
        edgeCount = 0;
    }

    
    public double getDensity() {
        int n = getIntersectionCount();
        if (n <= 1)
            return 0.0;
        int maxEdges = n * (n - 1); // For directed graph
        return (double) edgeCount / maxEdges;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder("Graph[\n");
        sb.append("  Intersections: ").append(getIntersectionCount()).append("\n");
        sb.append("  Roads: ").append(getRoadCount()).append("\n");
        sb.append("  Density: ").append(String.format("%.2f", getDensity())).append("\n");
        sb.append("]");
        return sb.toString();
    }
}
