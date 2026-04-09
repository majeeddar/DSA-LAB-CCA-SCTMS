package algorithms;

import datastructures.*;
import models.*;


public class CongestionAlgorithm {

    
    public static class CongestionRoad implements Comparable<CongestionRoad> {
        public Road road;
        public int congestionScore;

        public CongestionRoad(Road road, int congestionScore) {
            this.road = road;
            this.congestionScore = congestionScore;
        }

        @Override
        public int compareTo(CongestionRoad other) {
            
            return Integer.compare(other.congestionScore, this.congestionScore);
        }
    }

    
    public static PriorityQueue<CongestionRoad> detectCongestion(Graph graph, int threshold) {
        PriorityQueue<CongestionRoad> congestedRoads = new PriorityQueue<>();

        LinkedList<String> intersectionIds = graph.getAllIntersectionIds();
        LinkedList.Iterator<String> idIterator = intersectionIds.iterator();

        while (idIterator.hasNext()) {
            String id = idIterator.next();
            LinkedList<Road> roads = graph.getNeighbors(id);
            LinkedList.Iterator<Road> roadIterator = roads.iterator();

            while (roadIterator.hasNext()) {
                Road road = roadIterator.next();
                int load = road.getTrafficLoad();

                if (load >= threshold) {
                    congestedRoads.insert(new CongestionRoad(road, load));
                }
            }
        }

        return congestedRoads;
    }

    
    public static int calculateIntersectionCongestion(Graph graph, String intersectionId) {
        LinkedList<Road> incomingRoads = new LinkedList<>();
        LinkedList<Road> outgoingRoads = graph.getNeighbors(intersectionId);

        
        LinkedList<String> allIds = graph.getAllIntersectionIds();
        LinkedList.Iterator<String> idIterator = allIds.iterator();
        while (idIterator.hasNext()) {
            String otherInterId = idIterator.next();
            Road road = graph.getRoad(otherInterId, intersectionId);
            if (road != null) {
                incomingRoads.add(road);
            }
        }

        
        int totalCongestion = 0;
        int roadCount = 0;

        LinkedList.Iterator<Road> incomingIterator = incomingRoads.iterator();
        while (incomingIterator.hasNext()) {
            totalCongestion += incomingIterator.next().getTrafficLoad();
            roadCount++;
        }

        LinkedList.Iterator<Road> outgoingIterator = outgoingRoads.iterator();
        while (outgoingIterator.hasNext()) {
            totalCongestion += outgoingIterator.next().getTrafficLoad();
            roadCount++;
        }

        return roadCount > 0 ? totalCongestion / roadCount : 0;
    }

    
    public static LinkedList<Intersection> findAlternativeRoute(Graph graph,
            String sourceId,
            String destId,
            int congestionThreshold) {
       
        LinkedList<Intersection> altPath = AStarAlgorithm.findPath(graph, sourceId, destId);

        
        if (isPathCongested(graph, altPath, congestionThreshold)) {
            
            altPath = DijkstraAlgorithm.findShortestPath(graph, sourceId, destId);
        }

        return altPath;
    }

    
    private static boolean isPathCongested(Graph graph, LinkedList<Intersection> path, int threshold) {
        if (path == null || path.size() < 2) {
            return false;
        }

        for (int i = 0; i < path.size() - 1; i++) {
            Intersection current = path.get(i);
            Intersection next = path.get(i + 1);
            Road road = graph.getRoad(current.getId(), next.getId());

            if (road != null && road.getTrafficLoad() >= threshold) {
                return true;
            }
        }
        return false;
    }

    
    public static CustomHashMap<String, LinkedList<String>> suggestRerouting(Graph graph,
            CustomHashMap<String, Vehicle> vehicles,
            int congestionThreshold) {
        CustomHashMap<String, LinkedList<String>> suggestions = new CustomHashMap<>();

        
        PriorityQueue<CongestionRoad> congestedRoads = detectCongestion(graph, congestionThreshold);

        
        while (!congestedRoads.isEmpty()) {
            CongestionRoad cr = congestedRoads.extractMin();
            LinkedList<String> vehiclesToReroute = new LinkedList<>();

            
            LinkedList<String> vehicleIds = vehicles.keys();
            LinkedList.Iterator<String> vIdIterator = vehicleIds.iterator();

            while (vIdIterator.hasNext()) {
                String vId = vIdIterator.next();
                Vehicle v = vehicles.get(vId);

                
                if (isRoadInRoute(cr.road, v.getCurrentRoute())) {
                    vehiclesToReroute.add(vId);
                }
            }

            String roadKey = cr.road.getSource().getId() + "->" + cr.road.getDestination().getId();
            suggestions.put(roadKey, vehiclesToReroute);
        }

        return suggestions;
    }

    
    private static boolean isRoadInRoute(Road road, LinkedList<Intersection> route) {
        if (route == null || route.size() < 2) {
            return false;
        }

        for (int i = 0; i < route.size() - 1; i++) {
            Intersection current = route.get(i);
            Intersection next = route.get(i + 1);

            if (current.equals(road.getSource()) && next.equals(road.getDestination())) {
                return true;
            }
        }
        return false;
    }

    
    public static int calculateCityCongestion(Graph graph) {
        int totalLoad = 0;
        int roadCount = 0;

        LinkedList<String> intersectionIds = graph.getAllIntersectionIds();
        LinkedList.Iterator<String> idIterator = intersectionIds.iterator();

        while (idIterator.hasNext()) {
            String id = idIterator.next();
            LinkedList<Road> roads = graph.getNeighbors(id);
            LinkedList.Iterator<Road> roadIterator = roads.iterator();

            while (roadIterator.hasNext()) {
                Road road = roadIterator.next();
                totalLoad += road.getTrafficLoad();
                roadCount++;
            }
        }

        return roadCount > 0 ? totalLoad / roadCount : 0;
    }
}
