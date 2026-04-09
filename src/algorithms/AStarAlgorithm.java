package algorithms;

import datastructures.*;
import models.*;



public class AStarAlgorithm {

    private static class AStarNode implements Comparable<AStarNode> {
        String intersectionId;
        double fScore; 

        AStarNode(String intersectionId, double gScore, double hScore) {
            this.intersectionId = intersectionId;
            this.fScore = gScore + hScore;
        }

        @Override
        public int compareTo(AStarNode other) {
            return Double.compare(this.fScore, other.fScore);
        }

        @Override
        public boolean equals(Object obj) {
            if (this == obj)
                return true;
            if (obj == null || getClass() != obj.getClass())
                return false;
            AStarNode node = (AStarNode) obj;
            return intersectionId.equals(node.intersectionId);
        }

        @Override
        public int hashCode() {
            return intersectionId.hashCode();
        }
    }

    
    public static LinkedList<Intersection> findPath(Graph graph, String sourceId, String destId) {
        if (sourceId.equals(destId)) {
            LinkedList<Intersection> path = new LinkedList<>();
            path.add(graph.getIntersection(sourceId));
            return path;
        }

        Intersection destination = graph.getIntersection(destId);
        if (destination == null) {
            return new LinkedList<>();
        }

        
        CustomHashMap<String, Double> gScores = new CustomHashMap<>();
        CustomHashMap<String, String> previous = new CustomHashMap<>();
        PriorityQueue<AStarNode> openSet = new PriorityQueue<>();
        CustomHashMap<String, Boolean> closedSet = new CustomHashMap<>();

        
        LinkedList<String> allIds = graph.getAllIntersectionIds();
        LinkedList.Iterator<String> iterator = allIds.iterator();
        while (iterator.hasNext()) {
            String id = iterator.next();
            gScores.put(id, Double.MAX_VALUE);
            closedSet.put(id, false);
        }

        
        gScores.put(sourceId, 0.0);
        double hScore = calculateHeuristic(graph.getIntersection(sourceId), destination);
        openSet.insert(new AStarNode(sourceId, 0.0, hScore));

        
        while (!openSet.isEmpty()) {
            AStarNode current = openSet.extractMin();
            String currentId = current.intersectionId;

            
            if (currentId.equals(destId)) {
                return reconstructPath(graph, previous, sourceId, destId);
            }

            
            closedSet.put(currentId, true);

            
            LinkedList<Road> neighbors = graph.getNeighbors(currentId);
            LinkedList.Iterator<Road> roadIterator = neighbors.iterator();

            while (roadIterator.hasNext()) {
                Road road = roadIterator.next();
                String neighborId = road.getDestination().getId();

                
                if (closedSet.get(neighborId)) {
                    continue;
                }

                
                double tentativeGScore = gScores.get(currentId) + road.getWeight();

                
                if (tentativeGScore < gScores.get(neighborId)) {
                    previous.put(neighborId, currentId);
                    gScores.put(neighborId, tentativeGScore);

                    double h = calculateHeuristic(road.getDestination(), destination);
                    openSet.insert(new AStarNode(neighborId, tentativeGScore, h));
                }
            }
        }

        
        return new LinkedList<>();
    }

    
    private static double calculateHeuristic(Intersection from, Intersection to) {
        return from.distanceTo(to) / 100.0; // Convert to kilometers
    }

    
    private static LinkedList<Intersection> reconstructPath(Graph graph,
            CustomHashMap<String, String> previous,
            String sourceId,
            String destId) {
        LinkedList<Intersection> path = new LinkedList<>();
        String current = destId;

        
        while (current != null) {
            Intersection intersection = graph.getIntersection(current);
            if (intersection == null) {
                return new LinkedList<>();
            }
            path.add(intersection);
            current = previous.get(current);
        }

        // Reverse the path
        LinkedList<Intersection> reversedPath = new LinkedList<>();
        for (int i = path.size() - 1; i >= 0; i--) {
            reversedPath.add(path.get(i));
        }

        // Verify path
        if (reversedPath.isEmpty() ||
                !reversedPath.get(0).getId().equals(sourceId) ||
                !reversedPath.get(reversedPath.size() - 1).getId().equals(destId)) {
            return new LinkedList<>();
        }

        return reversedPath;
    }

    
    public static double calculatePathCost(Graph graph, LinkedList<Intersection> path) {
        if (path == null || path.size() < 2) {
            return 0;
        }

        double totalCost = 0;
        for (int i = 0; i < path.size() - 1; i++) {
            Intersection current = path.get(i);
            Intersection next = path.get(i + 1);
            Road road = graph.getRoad(current.getId(), next.getId());
            if (road != null) {
                totalCost += road.getWeight();
            }
        }
        return totalCost;
    }
}
