package console;

import simulation.*;
import models.*;
import datastructures.*;


public class ConsoleVisualizer {

    
    public void drawCityMap(TrafficSimulation simulation) {
        Graph graph = simulation.getCityGraph();
        LinkedList<Intersection> intersections = graph.getAllIntersections();

        if (intersections.isEmpty()) {
            System.out.println("  No city network initialized!");
            return;
        }

        
        double minX = Double.MAX_VALUE, maxX = Double.MIN_VALUE;
        double minY = Double.MAX_VALUE, maxY = Double.MIN_VALUE;

        LinkedList.Iterator<Intersection> iterator = intersections.iterator();
        while (iterator.hasNext()) {
            Intersection intersection = iterator.next();
            minX = Math.min(minX, intersection.getX());
            maxX = Math.max(maxX, intersection.getX());
            minY = Math.min(minY, intersection.getY());
            maxY = Math.max(maxY, intersection.getY());
        }

        int width = 60;
        int height = 20;
        char[][] map = new char[height][width];

        
        for (int i = 0; i < height; i++) {
            for (int j = 0; j < width; j++) {
                map[i][j] = ' ';
            }
        }

        
        iterator = intersections.iterator();
        while (iterator.hasNext()) {
            Intersection source = iterator.next();
            LinkedList<Road> roads = graph.getNeighbors(source.getId());
            LinkedList.Iterator<Road> roadIterator = roads.iterator();

            while (roadIterator.hasNext()) {
                Road road = roadIterator.next();
                Intersection dest = road.getDestination();

                int x1 = (int) ((source.getX() - minX) / (maxX - minX + 1) * (width - 1));
                int y1 = (int) ((source.getY() - minY) / (maxY - minY + 1) * (height - 1));
                int x2 = (int) ((dest.getX() - minX) / (maxX - minX + 1) * (width - 1));
                int y2 = (int) ((dest.getY() - minY) / (maxY - minY + 1) * (height - 1));

                
                char roadChar = road.isCongested() ? '█' : '─';
                if (Math.abs(x2 - x1) > Math.abs(y2 - y1)) {
                    
                    int step = x2 > x1 ? 1 : -1;
                    for (int x = x1; x != x2; x += step) {
                        if (x >= 0 && x < width && y1 >= 0 && y1 < height) {
                            map[y1][x] = roadChar;
                        }
                    }
                } else {
                    
                    int step = y2 > y1 ? 1 : -1;
                    char vRoadChar = road.isCongested() ? '█' : '│';
                    for (int y = y1; y != y2; y += step) {
                        if (x1 >= 0 && x1 < width && y >= 0 && y < height) {
                            map[y][x1] = vRoadChar;
                        }
                    }
                }
            }
        }

        
        iterator = intersections.iterator();
        while (iterator.hasNext()) {
            Intersection intersection = iterator.next();
            int x = (int) ((intersection.getX() - minX) / (maxX - minX + 1) * (width - 1));
            int y = (int) ((intersection.getY() - minY) / (maxY - minY + 1) * (height - 1));

            if (x >= 0 && x < width && y >= 0 && y < height) {
                TrafficLight.State state = intersection.getTrafficLight().getState();
                char symbol = state == TrafficLight.State.GREEN ? '●' : (state == TrafficLight.State.RED ? '○' : '◐');
                map[y][x] = symbol;
            }
        }

        
        System.out.println("  ┌" + "─".repeat(width) + "┐");
        for (int i = 0; i < height; i++) {
            System.out.print("  │");
            for (int j = 0; j < width; j++) {
                System.out.print(map[i][j]);
            }
            System.out.println("│");
        }
        System.out.println("  └" + "─".repeat(width) + "┘");

        
        System.out.println("\n  Legend:");
        System.out.println("    ● = Green Light    ○ = Red Light    ◐ = Yellow Light");
        System.out.println("    ─ = Normal Road    █ = Congested Road");
    }

    
    public void drawProgressBar(String label, int percentage) {
        int barLength = 30;
        int filled = (int) (barLength * percentage / 100.0);

        System.out.print("  " + label + " [");
        for (int i = 0; i < barLength; i++) {
            if (i < filled) {
                System.out.print("█");
            } else {
                System.out.print("░");
            }
        }
        System.out.println("] " + percentage + "%");
    }
}
