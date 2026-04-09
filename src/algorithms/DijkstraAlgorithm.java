package algorithms;

import datastructures.*;
import models.*;


public class DijkstraAlgorithm {

    
    private static class Node implements Comparable<Node> {
        String intersectionId;
        double distance;

        Node(String intersectionId, double distance) {
            this.intersectionId = intersectionId;
            this.distance = distance;
        }

        @Override
        public int compareTo(Node other) {
            return Double.compare(this.distance, other.distance);
        }

        @Override
        public boolean equals(Object obj) {
            if (this == obj)
                return true;
            if (obj == null || getClass() != obj.getClass())
                return false;
            Node node = (Node) obj;
            return intersectionId.equals(node.intersectionId);
        }

        @Override
        public int hashCode() {
            return intersectionId.hashCode();
        }
    }

    
    public static LinkedList<Intersection> findShortestPath(Graph graph, String sourceId, String destId) {
        if (sourceId.equals(destId)) {
            LinkedList<Intersection> path = new LinkedList<>();
            path.add(graph.getIntersection(sourceId));
            return path;
        }

        
        CustomHashMap<String, Double> distances = new CustomHashMap<>();
        CustomHashMap<String, String> previous = new CustomHashMap<>();
        PriorityQueue<Node> pq = new PriorityQueue<>();

        
        LinkedList<String> allIds = graph.getAllIntersectionIds();
        LinkedList.Iterator<String> iterator = allIds.iterator();
        while (iterator.hasNext()) {
            String id = iterator.next();
            distances.put(id, Double.MAX_VALUE);
        }
        distances.put(sourceId, 0.0);

       
        pq.insert(new Node(sourceId, 0.0));

        
        while (!pq.isEmpty()) {
            Node current = pq.extractMin();
            String currentId = current.intersectionId;

            
            if (currentId.equals(destId)) {
                break;
            }

            double currentDistance = distances.get(currentId);

            
            LinkedList<Road> neighbors = graph.getNeighbors(currentId);
            LinkedList.Iterator<Road> roadIterator = neighbors.iterator();

            while (roadIterator.hasNext()) {
                Road road = roadIterator.next();
                String neighborId = road.getDestination().getId();

                
                double newDistance = currentDistance + road.getWeight();

                if (newDistance < distances.get(neighborId)) {
                    distances.put(neighborId, newDistance);
                    previous.put(neighborId, currentId);
                    pq.insert(new Node(neighborId, newDistance));
                }
            }
        }

        
        return reconstructPath(graph, previous, sourceId, destId);
    }

    
    
    
    private static LinkedList<Intersection> reconstructPath(Graph graph,
            CustomHashMap<String, String> previous,
            String sourceId,
            String destId) {
        LinkedList<Intersection> path = new LinkedList<>();
        String current = destId;

        // Build path backwards
        while (current != null) {
            Intersection intersection = graph.getIntersection(current);
            if (intersection == null) {
                return new LinkedList<>(); 
            }
            path.add(intersection);
            current = previous.get(current);
        }

        
        LinkedList<Intersection> reversedPath = new LinkedList<>();
        for (int i = path.size() - 1; i >= 0; i--) {
            reversedPath.add(path.get(i));
        }

        
        if (reversedPath.isEmpty() ||
                !reversedPath.get(0).getId().equals(sourceId) ||
                !reversedPath.get(reversedPath.size() - 1).getId().equals(destId)) {
            return new LinkedList<>(); 
        }

        return reversedPath;
    }

    
     
     
    public static double calculatePathDistance(LinkedList<Intersection> path) {
        if (path == null || path.size() < 2) {
            return 0;
        }

        double totalDistance = 0;
        for (int i = 0; i < path.size() - 1; i++) {
            Intersection current = path.get(i);
            Intersection next = path.get(i + 1);
            totalDistance += current.distanceTo(next) / 100.0;
        }
        return totalDistance;
    }

    
    
        public static double calculatePathTime(Graph graph, LinkedList<Intersection> path) {
        if (path == null || path.size() < 2) {
            return 0;
        }

        double totalTime = 0;
        for (int i = 0; i < path.size() - 1; i++) {
            Intersection current = path.get(i);
            Intersection next = path.get(i + 1);
            Road road = graph.getRoad(current.getId(), next.getId());
            if (road != null) {
                totalTime += road.getTravelTime();
            }
        }
        return totalTime;
    }
}
