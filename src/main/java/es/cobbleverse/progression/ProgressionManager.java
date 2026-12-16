package es.cobbleverse.progression;

import com.cobblemon.mod.common.entity.pokemon.PokemonEntity;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.WorldSavePath;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.IdentityHashMap;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class ProgressionManager {
    private static final Map<MinecraftServer, Integer> UNLOCKED = new IdentityHashMap<>();
    private static final Map<MinecraftServer, Integer> LEVEL_CAPS = new IdentityHashMap<>();
    private static final Pattern SAVED_GENERATION = Pattern.compile("\\\"unlockedGeneration\\\"\\s*:\\s*(\\d+)");
    private static final Pattern SAVED_LEVEL_CAP = Pattern.compile("\\\"levelCap\\\"\\s*:\\s*(null|\\d+)", Pattern.CASE_INSENSITIVE);
    private static final Pattern GENERATION_LABEL = Pattern.compile("^gen([1-9])[a-z]?$", Pattern.CASE_INSENSITIVE);

    private ProgressionManager() {
    }

    public static void load(MinecraftServer server) {
        int generation = 1;
        Integer levelCap = null;
        Path file = getFile(server);
        if (Files.isRegularFile(file)) {
            try {
                String json = Files.readString(file, StandardCharsets.UTF_8);
                Matcher generationMatcher = SAVED_GENERATION.matcher(json);
                if (generationMatcher.find()) {
                    generation = Integer.parseInt(generationMatcher.group(1));
                }
                Matcher capMatcher = SAVED_LEVEL_CAP.matcher(json);
                if (capMatcher.find() && !capMatcher.group(1).equalsIgnoreCase("null")) {
                    levelCap = clampLevelCap(Integer.parseInt(capMatcher.group(1)));
                }
            } catch (Exception exception) {
                System.err.println("[Cobbleverse Progression] No se pudo leer cobbleprogress.json; se inicia en Kanto sin límite de nivel: " + exception.getMessage());
            }
        }
        UNLOCKED.put(server, clamp(generation));
        if (levelCap == null) {
            LEVEL_CAPS.remove(server);
        } else {
            LEVEL_CAPS.put(server, levelCap);
        }
    }

    public static void unload(MinecraftServer server) {
        UNLOCKED.remove(server);
        LEVEL_CAPS.remove(server);
    }

    public static int getUnlockedGeneration(MinecraftServer server) {
        return UNLOCKED.getOrDefault(server, 1);
    }

    public static Integer getLevelCap(MinecraftServer server) {
        return LEVEL_CAPS.get(server);
    }

    public static void setLevelCap(MinecraftServer server, int level) {
        LEVEL_CAPS.put(server, clampLevelCap(level));
        save(server);
    }

    public static void clearLevelCap(MinecraftServer server) {
        LEVEL_CAPS.remove(server);
        save(server);
    }

    public static void unlock(MinecraftServer server, int generation) {
        int newValue = Math.max(getUnlockedGeneration(server), clamp(generation));
        UNLOCKED.put(server, newValue);
        save(server);
    }

    public static void reset(MinecraftServer server) {
        UNLOCKED.put(server, 1);
        save(server);
    }

    public static int getGeneration(PokemonEntity pokemon) {
        Set<String> labels = pokemon.getPokemon().getSpecies().getLabels();
        if (labels == null) {
            return 0;
        }
        for (String label : labels) {
            Matcher matcher = GENERATION_LABEL.matcher(label);
            if (matcher.matches()) {
                return Integer.parseInt(matcher.group(1));
            }
        }
        // Unknown/custom species are left alone rather than accidentally blocking modpack content.
        return 0;
    }

    private static int clamp(int generation) {
        return Math.max(1, Math.min(9, generation));
    }

    private static int clampLevelCap(int level) {
        return Math.max(1, Math.min(100, level));
    }

    private static Path getFile(MinecraftServer server) {
        return server.getSavePath(WorldSavePath.ROOT).resolve("cobbleprogress.json");
    }

    private static void save(MinecraftServer server) {
        Path file = getFile(server);
        Integer levelCap = LEVEL_CAPS.get(server);
        String json = "{\n  \"unlockedGeneration\": " + getUnlockedGeneration(server)
                + ",\n  \"levelCap\": " + (levelCap == null ? "null" : levelCap) + "\n}\n";
        try {
            Files.writeString(file, json, StandardCharsets.UTF_8);
        } catch (IOException exception) {
            System.err.println("[Cobbleverse Progression] No se pudo guardar cobbleprogress.json: " + exception.getMessage());
        }
    }
}
