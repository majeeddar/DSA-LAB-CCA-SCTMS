package gui;

import java.awt.Color;
import java.awt.Font;
import java.awt.GradientPaint;
import javax.swing.BorderFactory;
import javax.swing.border.Border;

/**
 * Centralized style manager for consistent theming
 */
public class StyleManager {

    // Color Palette - Modern Smart City Theme
    public static final Color PRIMARY_COLOR = new Color(33, 150, 243); // Bright Blue
    public static final Color SECONDARY_COLOR = new Color(13, 71, 161); // Dark Blue
    public static final Color ACCENT_COLOR = new Color(255, 193, 7); // Amber
    public static final Color SUCCESS_COLOR = new Color(76, 175, 80); // Green
    public static final Color WARNING_COLOR = new Color(255, 152, 0); // Orange
    public static final Color DANGER_COLOR = new Color(244, 67, 54); // Red

    public static final Color BACKGROUND_DARK = new Color(18, 18, 18); // Almost Black
    public static final Color BACKGROUND_MEDIUM = new Color(33, 33, 33); // Dark Gray
    public static final Color BACKGROUND_LIGHT = new Color(48, 48, 48); // Medium Gray
    public static final Color TEXT_PRIMARY = new Color(255, 255, 255); // White
    public static final Color TEXT_SECONDARY = new Color(189, 189, 189); // Light Gray

    // Traffic Colors
    public static final Color TRAFFIC_GREEN = new Color(76, 175, 80);
    public static final Color TRAFFIC_YELLOW = new Color(255, 235, 59);
    public static final Color TRAFFIC_RED = new Color(244, 67, 54);

    // Road Congestion Colors
    public static final Color ROAD_CLEAR = new Color(76, 175, 80);
    public static final Color ROAD_LIGHT = new Color(139, 195, 74);
    public static final Color ROAD_MEDIUM = new Color(255, 193, 7);
    public static final Color ROAD_HEAVY = new Color(255, 152, 0);
    public static final Color ROAD_CONGESTED = new Color(244, 67, 54);

    // Fonts
    public static final Font FONT_TITLE = new Font("Segoe UI", Font.BOLD, 24);
    public static final Font FONT_HEADER = new Font("Segoe UI", Font.BOLD, 18);
    public static final Font FONT_SUBHEADER = new Font("Segoe UI", Font.BOLD, 14);
    public static final Font FONT_NORMAL = new Font("Segoe UI", Font.PLAIN, 12);
    public static final Font FONT_SMALL = new Font("Segoe UI", Font.PLAIN, 10);
    public static final Font FONT_MONO = new Font("Consolas", Font.PLAIN, 11);

    /**
     * Get gradient paint for backgrounds
     */
    public static GradientPaint getGradientPaint(int width, int height, Color color1, Color color2) {
        return new GradientPaint(0, 0, color1, 0, height, color2);
    }

    /**
     * Get congestion color based on percentage
     */
    public static Color getCongestionColor(int percentage) {
        if (percentage < 25)
            return ROAD_CLEAR;
        if (percentage < 50)
            return ROAD_LIGHT;
        if (percentage < 75)
            return ROAD_MEDIUM;
        if (percentage < 90)
            return ROAD_HEAVY;
        return ROAD_CONGESTED;
    }

    /**
     * Create rounded border
     */
    public static Border createRoundedBorder(Color color, int thickness) {
        return BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(color, thickness, true),
                BorderFactory.createEmptyBorder(10, 10, 10, 10));
    }

    /**
     * Create panel border
     */
    public static Border createPanelBorder(String title) {
        return BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(PRIMARY_COLOR, 2, true),
                title,
                javax.swing.border.TitledBorder.LEFT,
                javax.swing.border.TitledBorder.TOP,
                FONT_SUBHEADER,
                TEXT_PRIMARY);
    }

    /**
     * Lighten a color
     */
    public static Color lighten(Color color, double factor) {
        int r = Math.min(255, (int) (color.getRed() + (255 - color.getRed()) * factor));
        int g = Math.min(255, (int) (color.getGreen() + (255 - color.getGreen()) * factor));
        int b = Math.min(255, (int) (color.getBlue() + (255 - color.getBlue()) * factor));
        return new Color(r, g, b);
    }

    /**
     * Darken a color
     */
    public static Color darken(Color color, double factor) {
        int r = Math.max(0, (int) (color.getRed() * (1 - factor)));
        int g = Math.max(0, (int) (color.getGreen() * (1 - factor)));
        int b = Math.max(0, (int) (color.getBlue() * (1 - factor)));
        return new Color(r, g, b);
    }
}
