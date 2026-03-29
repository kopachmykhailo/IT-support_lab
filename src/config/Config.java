package config;

import java.io.*;
import java.util.*;

public class Config {

    private static Map<String, String> values = new HashMap<>();

    public static void load() {
        File file = new File("config.json");

        if (!file.exists()) {
            System.out.println("Config file not found!");
            return;
        }

        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = br.readLine()) != null) {
                line = line.trim()
                        .replace("{", "")
                        .replace("}", "")
                        .replace("\"", "")
                        .replace(",", "");

                if (line.contains(":")) {
                    String[] parts = line.split(":");
                    values.put(parts[0].trim(), parts[1].trim());
                }
            }
        } catch (Exception e) {
            System.out.println("Config read error");
        }
    }

    public static String get(String key) {
        return values.getOrDefault(key, "");
    }
}