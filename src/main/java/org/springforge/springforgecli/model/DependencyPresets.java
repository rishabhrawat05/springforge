package org.springforge.springforgecli.model;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class DependencyPresets {

    private DependencyPresets() {}

    public static final Map<String, String> DB_DRIVER_IDS = new HashMap<>();

    public static List<String> resolve(String db, Metadata metadata) {
        List<String> requestedIds = new ArrayList<>();
        if (db != null && !db.isBlank()) {
            String dbDriverId = resolveDbDriverId(db, metadata);
            if (dbDriverId != null) {
                requestedIds.add(dbDriverId);
                requestedIds.add("data-jpa");
            } else {
                System.err.println("Unknown -db value: \"" + db + "\". No matching SQL/NoSQL driver found.");
            }
        }
        return requestedIds.stream()
                .filter(id -> metadata.getDependencies().stream()
                        .anyMatch(d -> d.getId().equals(id)))
                .distinct()
                .toList();
    }
    private static String resolveDbDriverId(String db, Metadata metadata) {
        String needle = db.trim().toLowerCase();

        return metadata.getDependencies().stream()
                .filter(d -> "SQL".equalsIgnoreCase(d.getCategory()) || "NoSQL".equalsIgnoreCase(d.getCategory()))
                .filter(d -> d.getName().toLowerCase().contains(needle)
                        || d.getId().toLowerCase().contains(needle))
                .map(Dependency::getId)
                .findFirst()
                .orElse(null);
    }
}
