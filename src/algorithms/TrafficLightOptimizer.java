package algorithms;

import models.*;



public class TrafficLightOptimizer {

    
    
    
    public static void optimizeTiming(TrafficLight light, int approachingVehicles, int waitingVehicles) {
        if (!light.isAdaptive()) {
            return;
        }

        
        int totalVehicles = approachingVehicles + waitingVehicles;

        
        if (totalVehicles > 20) {
            
            light.setGreenDuration(50);
            light.setRedDuration(15);
        } else if (totalVehicles > 10) {
            
            light.setGreenDuration(40);
            light.setRedDuration(25);
        } else if (totalVehicles > 5) {
            
            light.setGreenDuration(30);
            light.setRedDuration(30);
        } else {
            
            light.setGreenDuration(20);
            light.setRedDuration(35);
        }
    }

    
     
    
    public static int calculateGreenWaveDelay(Road road, int previousLightDelay) {
        
        double travelTime = road.getTravelTime();

        
        return (int) (previousLightDelay + travelTime) % 60; 
    }

    
     
    
    public static void optimizeForEmergency(TrafficLight light) {
        
        light.forceGreen();
        light.setGreenDuration(15); 
    }

    
     
     
    public static int calculateOptimalCycleLength(int averageVehiclesPerHour) {
        
        if (averageVehiclesPerHour > 1000) {
            return 120; 
        } else if (averageVehiclesPerHour > 500) {
            return 90; 
        } else if (averageVehiclesPerHour > 200) {
            return 60; 
        } else {
            return 45; 
        }
    }

    
    
    
    public static void balanceIntersection(TrafficLight northSouth,
            TrafficLight eastWest,
            int nsTraffic,
            int ewTraffic) {
        int totalTraffic = nsTraffic + ewTraffic;
        if (totalTraffic == 0) {
            return;
        }

        
        int cycleLength = 60; 
        int nsGreen = (int) (cycleLength * 0.9 * nsTraffic / totalTraffic);
        int ewGreen = (int) (cycleLength * 0.9 * ewTraffic / totalTraffic);

        
        nsGreen = Math.max(nsGreen, 10);
        ewGreen = Math.max(ewGreen, 10);

        northSouth.setGreenDuration(nsGreen);
        eastWest.setGreenDuration(ewGreen);
    }

    
    public static void adjustForTimeOfDay(TrafficLight light, int hourOfDay) {
        
        if ((hourOfDay >= 7 && hourOfDay <= 9) || (hourOfDay >= 17 && hourOfDay <= 19)) {
            light.setGreenDuration(45);
            light.setRedDuration(20);
        }
        
        else if (hourOfDay >= 23 || hourOfDay <= 5) {
            light.setGreenDuration(15);
            light.setRedDuration(40);
        }
        
        else {
            light.setGreenDuration(30);
            light.setRedDuration(30);
        }
    }
}
