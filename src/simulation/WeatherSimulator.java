package simulation;

/**
 * Simulates weather conditions and their effects on traffic
 */
public class WeatherSimulator {
    public enum WeatherCondition {
        CLEAR, RAIN, SNOW, FOG
    }

    private WeatherCondition currentWeather;
    private int hourOfDay;

    public WeatherSimulator() {
        this.currentWeather = WeatherCondition.CLEAR;
        this.hourOfDay = 12; // Noon
    }

    /**
     * Get speed multiplier based on weather
     */
    public double getSpeedMultiplier() {
        switch (currentWeather) {
            case CLEAR:
                return 1.0;
            case RAIN:
                return 0.8;
            case SNOW:
                return 0.6;
            case FOG:
                return 0.7;
            default:
                return 1.0;
        }
    }

    /**
     * Get visibility multiplier
     */
    public double getVisibilityMultiplier() {
        switch (currentWeather) {
            case CLEAR:
                return 1.0;
            case RAIN:
                return 0.9;
            case SNOW:
                return 0.7;
            case FOG:
                return 0.5;
            default:
                return 1.0;
        }
    }

    /**
     * Check if weather affects routing
     */
    public boolean affectsRoute() {
        return currentWeather != WeatherCondition.CLEAR;
    }

    /**
     * Get traffic multiplier based on time of day
     */
    public double getTimeOfDayMultiplier() {
        // Peak hours (7-9 AM, 5-7 PM)
        if ((hourOfDay >= 7 && hourOfDay <= 9) || (hourOfDay >= 17 && hourOfDay <= 19)) {
            return 1.5;
        }
        // Late night (11 PM - 5 AM)
        else if (hourOfDay >= 23 || hourOfDay <= 5) {
            return 0.3;
        }
        // Normal hours
        return 1.0;
    }

    /**
     * Update time of day
     */
    public void advanceTime() {
        hourOfDay = (hourOfDay + 1) % 24;
    }

    // Getters and setters
    public WeatherCondition getCurrentWeather() {
        return currentWeather;
    }

    public void setCurrentWeather(WeatherCondition weather) {
        this.currentWeather = weather;
    }

    public int getHourOfDay() {
        return hourOfDay;
    }

    public void setHourOfDay(int hour) {
        this.hourOfDay = hour % 24;
    }

    /**
     * Get weather description
     */
    public String getWeatherDescription() {
        String weather = currentWeather.toString();
        return weather.charAt(0) + weather.substring(1).toLowerCase();
    }

    /**
     * Get time description
     */
    public String getTimeDescription() {
        if (hourOfDay == 0)
            return "12:00 AM";
        if (hourOfDay < 12)
            return hourOfDay + ":00 AM";
        if (hourOfDay == 12)
            return "12:00 PM";
        return (hourOfDay - 12) + ":00 PM";
    }
}
