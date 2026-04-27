package com.example.diplom.ui;

import java.util.Locale;

public final class ZoneRowStyleUtil {
    private ZoneRowStyleUtil() {
    }

    public static String styleByZone(String zoneName, String colorCode) {
        String color = normalizeColor(colorCode);
        if (color == null) {
            color = byZoneName(zoneName);
        }
        if (color == null) {
            return "";
        }
        String textColor = "#111111";
        if ("#dc143c".equalsIgnoreCase(color) || "#b22222".equalsIgnoreCase(color)) {
            textColor = "#ffffff";
        }
        return "-fx-background-color: " + color + "; -fx-text-background-color: " + textColor + ";";
    }

    public static String controlStyleByZone(String zoneName, String colorCode) {
        String color = normalizeColor(colorCode);
        if (color == null) {
            color = byZoneName(zoneName);
        }
        if (color == null) {
            return "";
        }
        String textColor = "#111111";
        if ("#dc143c".equalsIgnoreCase(color) || "#b22222".equalsIgnoreCase(color)) {
            textColor = "#ffffff";
        }
        return "-fx-background-color: " + color + "; -fx-text-fill: " + textColor + ";";
    }

    private static String normalizeColor(String raw) {
        if (raw == null || raw.isBlank()) {
            return null;
        }
        String value = raw.trim().toLowerCase(Locale.ROOT);
        return switch (value) {
            case "green", "зеленая", "зелёная" -> "#90ee90";
            case "yellow", "желтая", "жёлтая" -> "#fff59d";
            case "red", "красная" -> "#f08080";
            default -> value.startsWith("#") ? value : null;
        };
    }

    private static String byZoneName(String zoneName) {
        if (zoneName == null || zoneName.isBlank()) {
            return null;
        }
        String value = zoneName.trim().toLowerCase(Locale.ROOT);
        return switch (value) {
            case "green", "зеленая", "зелёная" -> "#90ee90";
            case "yellow", "желтая", "жёлтая" -> "#fff59d";
            case "red", "красная" -> "#f08080";
            default -> null;
        };
    }
}
