package dev.oversight.visuals;

import net.minecraft.client.Minecraft;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

public final class ClientSettings {
    private static final Properties VALUES = new Properties();
    private static final Path FILE = Minecraft.getInstance().gameDirectory.toPath()
            .resolve("config").resolve("oversight_visuals.properties");

    private static String language = "en";
    private static int panelColor = 0xF0141420;
    private static int watermarkColor = 0xFFB477FF;
    private static int panelX = -1;
    private static int panelY = -1;
    private static boolean loaded;

    private ClientSettings() { }

    public static void load() {
        if (loaded) return;
        loaded = true;
        if (Files.exists(FILE)) {
            try (InputStream input = Files.newInputStream(FILE)) {
                VALUES.load(input);
                language = VALUES.getProperty("language", "en");
                if (!language.equals("ru") && !language.equals("en")) language = "en";
                panelColor = parseColor(VALUES.getProperty("panelColor"), panelColor);
                watermarkColor = parseColor(VALUES.getProperty("watermarkColor"), watermarkColor);
                panelX = parseInt(VALUES.getProperty("panelX"), -1);
                panelY = parseInt(VALUES.getProperty("panelY"), -1);
            } catch (IOException ignored) { }
        }
    }

    public static void save() {
        load();
        VALUES.setProperty("language", language);
        VALUES.setProperty("panelColor", Integer.toUnsignedString(panelColor));
        VALUES.setProperty("watermarkColor", Integer.toUnsignedString(watermarkColor));
        VALUES.setProperty("panelX", Integer.toString(panelX));
        VALUES.setProperty("panelY", Integer.toString(panelY));
        try {
            Files.createDirectories(FILE.getParent());
            try (OutputStream output = Files.newOutputStream(FILE)) {
                VALUES.store(output, "OVERSIGHT VISUALS settings");
            }
        } catch (IOException ignored) { }
    }

    public static String language() { load(); return language; }
    public static void toggleLanguage() {
        load();
        language = language.equals("en") ? "ru" : "en";
        save();
    }
    public static boolean russian() { return language().equals("ru"); }

    public static int panelColor() { load(); return panelColor; }
    public static int watermarkColor() { load(); return watermarkColor; }
    public static void cyclePanelColor() {
        panelColor = nextColor(panelColor);
        save();
    }
    public static void cycleWatermarkColor() {
        watermarkColor = nextColor(watermarkColor);
        save();
    }

    public static int panelX() { load(); return panelX; }
    public static int panelY() { load(); return panelY; }
    public static void setPanelPosition(int x, int y) {
        panelX = x;
        panelY = y;
        save();
    }

    private static int nextColor(int current) {
        int[] colors = {0xF0141420, 0xF01B2030, 0xF022182C, 0xF01B2928, 0xF02A2020};
        for (int i = 0; i < colors.length; i++) {
            if (colors[i] == current) return colors[(i + 1) % colors.length];
        }
        return colors[0];
    }

    private static int parseColor(String value, int fallback) {
        try { return value == null ? fallback : (int) Long.parseLong(value); }
        catch (NumberFormatException ignored) { return fallback; }
    }

    private static int parseInt(String value, int fallback) {
        try { return value == null ? fallback : Integer.parseInt(value); }
        catch (NumberFormatException ignored) { return fallback; }
    }
}
