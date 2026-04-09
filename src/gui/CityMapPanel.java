package gui;

import simulation.*;
import models.*;
import datastructures.*;
import javax.swing.*;
import java.awt.*;
import java.awt.geom.*;


public class CityMapPanel extends JPanel {
    private TrafficSimulation simulation;
    private boolean showCongestionHeatmap;
    private boolean showVehicles;
    private boolean showLabels;

    public CityMapPanel(TrafficSimulation simulation) {
        this.simulation = simulation;
        this.showCongestionHeatmap = true;
        this.showVehicles = true;
        this.showLabels = false;

        setBackground(StyleManager.BACKGROUND_DARK);
        setPreferredSize(new Dimension(800, 600));
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;

        
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2d.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        Graph graph = simulation.getCityGraph();
        if (graph.getIntersectionCount() == 0) {
            drawNoDataMessage(g2d);
            return;
        }

        
        LinkedList<Intersection> intersections = graph.getAllIntersections();
        double[] bounds = calculateBounds(intersections);

        
        drawRoads(g2d, graph, bounds);

        
        drawIntersections(g2d, intersections, bounds);

        
        if (showVehicles) {
            drawVehicles(g2d, bounds);
        }
    }

    
    private double[] calculateBounds(LinkedList<Intersection> intersections) {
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

        return new double[] { minX, maxX, minY, maxY };
    }

    
    private Point2D.Double worldToScreen(double x, double y, double[] bounds) {
        double padding = 50;
        double scaleX = (getWidth() - 2 * padding) / (bounds[1] - bounds[0] + 1);
        double scaleY = (getHeight() - 2 * padding) / (bounds[3] - bounds[2] + 1);

        double screenX = (x - bounds[0]) * scaleX + padding;
        double screenY = (y - bounds[2]) * scaleY + padding;

        return new Point2D.Double(screenX, screenY);
    }

    
    private void drawRoads(Graphics2D g2d, Graph graph, double[] bounds) {
        LinkedList<Intersection> intersections = graph.getAllIntersections();
        LinkedList.Iterator<Intersection> iterator = intersections.iterator();

        while (iterator.hasNext()) {
            Intersection source = iterator.next();
            Point2D.Double sourcePos = worldToScreen(source.getX(), source.getY(), bounds);

            LinkedList<Road> roads = graph.getNeighbors(source.getId());
            LinkedList.Iterator<Road> roadIterator = roads.iterator();

            while (roadIterator.hasNext()) {
                Road road = roadIterator.next();
                Intersection dest = road.getDestination();
                Point2D.Double destPos = worldToScreen(dest.getX(), dest.getY(), bounds);

                
                Color roadColor = showCongestionHeatmap ? StyleManager.getCongestionColor(road.getTrafficLoad())
                        : StyleManager.TEXT_SECONDARY;

                g2d.setColor(roadColor);
                g2d.setStroke(new BasicStroke(3, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2d.draw(new Line2D.Double(sourcePos, destPos));

                
                drawArrow(g2d, sourcePos, destPos, roadColor);
            }
        }
    }

    
    private void drawArrow(Graphics2D g2d, Point2D.Double from, Point2D.Double to, Color color) {
        double dx = to.x - from.x;
        double dy = to.y - from.y;
        double angle = Math.atan2(dy, dx);

        double midX = (from.x + to.x) / 2;
        double midY = (from.y + to.y) / 2;

        int arrowSize = 6;
        Polygon arrow = new Polygon();
        arrow.addPoint((int) midX, (int) midY);
        arrow.addPoint(
                (int) (midX - arrowSize * Math.cos(angle - Math.PI / 6)),
                (int) (midY - arrowSize * Math.sin(angle - Math.PI / 6)));
        arrow.addPoint(
                (int) (midX - arrowSize * Math.cos(angle + Math.PI / 6)),
                (int) (midY - arrowSize * Math.sin(angle + Math.PI / 6)));

        g2d.setColor(color);
        g2d.fill(arrow);
    }

    
    private void drawIntersections(Graphics2D g2d, LinkedList<Intersection> intersections, double[] bounds) {
        LinkedList.Iterator<Intersection> iterator = intersections.iterator();

        while (iterator.hasNext()) {
            Intersection intersection = iterator.next();
            Point2D.Double pos = worldToScreen(intersection.getX(), intersection.getY(), bounds);

            
            TrafficLight light = intersection.getTrafficLight();
            Color lightColor = getTrafficLightColor(light.getState());

            // Draw glow effect
            g2d.setColor(new Color(lightColor.getRed(), lightColor.getGreen(), lightColor.getBlue(), 50));
            g2d.fill(new Ellipse2D.Double(pos.x - 15, pos.y - 15, 30, 30));

            // Draw light
            g2d.setColor(lightColor);
            g2d.fill(new Ellipse2D.Double(pos.x - 10, pos.y - 10, 20, 20));

            // Draw border
            g2d.setColor(StyleManager.TEXT_PRIMARY);
            g2d.setStroke(new BasicStroke(2));
            g2d.draw(new Ellipse2D.Double(pos.x - 10, pos.y - 10, 20, 20));

            // Draw label if enabled
            if (showLabels) {
                g2d.setFont(StyleManager.FONT_SMALL);
                g2d.setColor(StyleManager.TEXT_PRIMARY);
                String label = intersection.getId();
                g2d.drawString(label, (int) pos.x + 12, (int) pos.y + 5);
            }
        }
    }

    /**
     * Draw vehicles on the map
     */
    private void drawVehicles(Graphics2D g2d, double[] bounds) {
        CustomHashMap<String, Vehicle> vehicles = simulation.getVehicles();
        LinkedList<String> vehicleIds = vehicles.keys();
        LinkedList.Iterator<String> iterator = vehicleIds.iterator();

        while (iterator.hasNext()) {
            String id = iterator.next();
            Vehicle vehicle = vehicles.get(id);
            Intersection current = vehicle.getCurrentIntersection();

            Point2D.Double pos = worldToScreen(current.getX(), current.getY(), bounds);

            // Choose color based on vehicle type
            Color vehicleColor = vehicle.isEmergency() ? StyleManager.DANGER_COLOR : StyleManager.PRIMARY_COLOR;

            // Draw vehicle as small rectangle
            int size = vehicle.isEmergency() ? 8 : 6;
            g2d.setColor(vehicleColor);
            g2d.fill(new Rectangle2D.Double(pos.x - size / 2, pos.y - size / 2, size, size));

            // Draw border
            g2d.setColor(StyleManager.TEXT_PRIMARY);
            g2d.setStroke(new BasicStroke(1));
            g2d.draw(new Rectangle2D.Double(pos.x - size / 2, pos.y - size / 2, size, size));
        }
    }

   
    private Color getTrafficLightColor(TrafficLight.State state) {
        switch (state) {
            case GREEN:
                return StyleManager.TRAFFIC_GREEN;
            case YELLOW:
                return StyleManager.TRAFFIC_YELLOW;
            case RED:
                return StyleManager.TRAFFIC_RED;
            default:
                return StyleManager.TEXT_SECONDARY;
        }
    }

    
    private void drawNoDataMessage(Graphics2D g2d) {
        g2d.setColor(StyleManager.TEXT_SECONDARY);
        g2d.setFont(StyleManager.FONT_HEADER);
        String message = "No city network initialized";
        FontMetrics fm = g2d.getFontMetrics();
        int x = (getWidth() - fm.stringWidth(message)) / 2;
        int y = getHeight() / 2;
        g2d.drawString(message, x, y);
    }

    // Setters for view options
    public void setShowCongestionHeatmap(boolean show) {
        this.showCongestionHeatmap = show;
        repaint();
    }

    public void setShowVehicles(boolean show) {
        this.showVehicles = show;
        repaint();
    }

    public void setShowLabels(boolean show) {
        this.showLabels = show;
        repaint();
    }
}
