package models;

/**
 * Traffic light states and control
 */
public class TrafficLight {
    public enum State {
        RED, YELLOW, GREEN
    }

    private String intersectionId;
    private State currentState;
    private int redDuration; // seconds
    private int yellowDuration; // seconds
    private int greenDuration; // seconds
    private int timeInCurrentState;
    private boolean isAdaptive;

    public TrafficLight(String intersectionId) {
        this.intersectionId = intersectionId;
        this.currentState = State.RED;
        this.redDuration = 30;
        this.yellowDuration = 3;
        this.greenDuration = 30;
        this.timeInCurrentState = 0;
        this.isAdaptive = true;
    }

    /**
     * Cycle the traffic light through states
     */
    public void cycle() {
        timeInCurrentState++;

        switch (currentState) {
            case RED:
                if (timeInCurrentState >= redDuration) {
                    setState(State.GREEN);
                }
                break;
            case GREEN:
                if (timeInCurrentState >= greenDuration) {
                    setState(State.YELLOW);
                }
                break;
            case YELLOW:
                if (timeInCurrentState >= yellowDuration) {
                    setState(State.RED);
                }
                break;
        }
    }

    /**
     * Set the traffic light state
     */
    public void setState(State state) {
        this.currentState = state;
        this.timeInCurrentState = 0;
    }

    /**
     * Force traffic light to green (for emergency vehicles)
     */
    public void forceGreen() {
        setState(State.GREEN);
    }

    /**
     * Optimize timing based on traffic load
     */
    public void optimizeTiming(int trafficLoad) {
        if (!isAdaptive)
            return;

        // Adjust green duration based on traffic
        if (trafficLoad > 80) {
            greenDuration = 45;
            redDuration = 20;
        } else if (trafficLoad > 50) {
            greenDuration = 35;
            redDuration = 25;
        } else {
            greenDuration = 30;
            redDuration = 30;
        }
    }

    // Getters and setters
    public State getState() {
        return currentState;
    }

    public int getRedDuration() {
        return redDuration;
    }

    public void setRedDuration(int redDuration) {
        this.redDuration = redDuration;
    }

    public int getYellowDuration() {
        return yellowDuration;
    }

    public void setYellowDuration(int yellowDuration) {
        this.yellowDuration = yellowDuration;
    }

    public int getGreenDuration() {
        return greenDuration;
    }

    public void setGreenDuration(int greenDuration) {
        this.greenDuration = greenDuration;
    }

    public int getTimeInCurrentState() {
        return timeInCurrentState;
    }

    public boolean isAdaptive() {
        return isAdaptive;
    }

    public void setAdaptive(boolean adaptive) {
        isAdaptive = adaptive;
    }

    public String getIntersectionId() {
        return intersectionId;
    }

    /**
     * Check if vehicles can pass
     */
    public boolean canPass() {
        return currentState == State.GREEN;
    }

    @Override
    public String toString() {
        return "TrafficLight{" +
                "state=" + currentState +
                ", time=" + timeInCurrentState +
                ", adaptive=" + isAdaptive +
                '}';
    }
}
