package es.cobbleverse.progression;

import com.cobblemon.mod.common.api.pokemon.evolution.Evolution;
import com.cobblemon.mod.common.api.pokemon.evolution.PreEvolution;
import com.cobblemon.mod.common.api.pokemon.PokemonProperties;
import com.cobblemon.mod.common.api.pokemon.requirement.Requirement;
import com.cobblemon.mod.common.entity.pokemon.PokemonEntity;
import com.cobblemon.mod.common.pokemon.FormData;
import com.cobblemon.mod.common.pokemon.Pokemon;
import com.cobblemon.mod.common.pokemon.Species;
import com.cobblemon.mod.common.pokemon.requirements.LevelRequirement;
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
    private static final Map<MinecraftServer, Boolean> SPECIAL_ALL = new IdentityHashMap<>();
    private static final Map<MinecraftServer, Map<String, Boolean>> SPECIAL_CATEGORIES = new IdentityHashMap<>();
    private static final Map<MinecraftServer, Map<String, Boolean>> SPECIAL_SPECIES = new IdentityHashMap<>();
    private static final Pattern SAVED_GENERATION = Pattern.compile("\\\"unlockedGeneration\\\"\\s*:\\s*(\\d+)");
    private static final Pattern SAVED_LEVEL_CAP = Pattern.compile("\\\"levelCap\\\"\\s*:\\s*(null|\\d+)", Pattern.CASE_INSENSITIVE);
    private static final Pattern SAVED_SPECIAL_ALL = Pattern.compile("\"specialAllEnabled\"\\s*:\\s*(true|false)", Pattern.CASE_INSENSITIVE);
    private static final Pattern SAVED_SPECIAL_CATEGORIES = Pattern.compile("\"specialCategories\"\\s*:\\s*\\{([^}]*)\\}", Pattern.CASE_INSENSITIVE);
    private static final Pattern SAVED_SPECIAL_SPECIES = Pattern.compile("\"specialSpecies\"\\s*:\\s*\\{([^}]*)\\}", Pattern.CASE_INSENSITIVE);
    private static final Pattern JSON_BOOLEAN_ENTRY = Pattern.compile("\"([^\"]+)\"\\s*:\\s*(true|false)", Pattern.CASE_INSENSITIVE);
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

        boolean allEnabled = false;
        Map<String, Boolean> categories = new java.util.LinkedHashMap<>();
        Map<String, Boolean> species = new java.util.LinkedHashMap<>();
        if (Files.isRegularFile(file)) {
            try {
                String json = Files.readString(file, StandardCharsets.UTF_8);
                Matcher allMatcher = SAVED_SPECIAL_ALL.matcher(json);
                if (allMatcher.find()) allEnabled = Boolean.parseBoolean(allMatcher.group(1));
                readBooleanMap(json, SAVED_SPECIAL_CATEGORIES, categories);
                readBooleanMap(json, SAVED_SPECIAL_SPECIES, species);
            } catch (Exception exception) {
                System.err.println("[Cobbleverse Progression] No se pudo leer la configuración de Pokémon especiales: " + exception.getMessage());
            }
        }
        SPECIAL_ALL.put(server, allEnabled);
        SPECIAL_CATEGORIES.put(server, categories);
        SPECIAL_SPECIES.put(server, species);
    }

    public static void unload(MinecraftServer server) {
        UNLOCKED.remove(server);
        LEVEL_CAPS.remove(server);
        SPECIAL_ALL.remove(server);
        SPECIAL_CATEGORIES.remove(server);
        SPECIAL_SPECIES.remove(server);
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

    public static boolean areAllSpecialEnabled(MinecraftServer server) {
        return SPECIAL_ALL.getOrDefault(server, false);
    }

    public static void setAllSpecial(MinecraftServer server, boolean enabled) {
        SPECIAL_ALL.put(server, enabled);
        SPECIAL_CATEGORIES.put(server, new java.util.LinkedHashMap<>());
        SPECIAL_SPECIES.put(server, new java.util.LinkedHashMap<>());
        save(server);
    }

    public static void setSpecialCategory(MinecraftServer server, String category, boolean enabled) {
        SPECIAL_CATEGORIES.computeIfAbsent(server, ignored -> new java.util.LinkedHashMap<>())
                .put(normalizeKey(category), enabled);
        save(server);
    }

    public static void setSpecialSpecies(MinecraftServer server, String species, boolean enabled) {
        SPECIAL_SPECIES.computeIfAbsent(server, ignored -> new java.util.LinkedHashMap<>())
                .put(normalizeKey(species), enabled);
        save(server);
    }

    public static void clearSpecialCategory(MinecraftServer server, String category) {
        SPECIAL_CATEGORIES.computeIfAbsent(server, ignored -> new java.util.LinkedHashMap<>())
                .remove(normalizeKey(category));
        save(server);
    }

    public static void clearSpecialSpecies(MinecraftServer server, String species) {
        SPECIAL_SPECIES.computeIfAbsent(server, ignored -> new java.util.LinkedHashMap<>())
                .remove(normalizeKey(species));
        save(server);
    }

    public static boolean isSpecialAllowed(MinecraftServer server, Pokemon pokemon) {
        if (pokemon == null || pokemon.getSpecies() == null) return true;
        Set<String> labels = pokemon.getSpecies().getLabels();
        if (labels == null) return true;

        String speciesName = normalizeKey(pokemon.getSpecies().getName());
        String speciesPath = normalizeKey(pokemon.getSpecies().getResourceIdentifier().getPath());
        Map<String, Boolean> individual = SPECIAL_SPECIES.getOrDefault(server, java.util.Map.of());
        if (individual.containsKey(speciesName)) return individual.get(speciesName);
        if (individual.containsKey(speciesPath)) return individual.get(speciesPath);

        Map<String, Boolean> categories = SPECIAL_CATEGORIES.getOrDefault(server, java.util.Map.of());
        if (labels.contains("legendary") || labels.contains("restricted")) {
            return categories.getOrDefault("legendary", areAllSpecialEnabled(server));
        }
        if (labels.contains("mythical")) {
            return categories.getOrDefault("mythical", areAllSpecialEnabled(server));
        }
        if (labels.contains("ultra_beast")) {
            return categories.getOrDefault("ultra_beast", areAllSpecialEnabled(server));
        }
        return true;
    }

    private static String normalizeKey(String value) {
        if (value == null) return "";
        return value.toLowerCase(java.util.Locale.ROOT).replaceAll("[^a-z0-9]", "");
    }

    private static void readBooleanMap(String json, Pattern objectPattern, Map<String, Boolean> destination) {
        Matcher objectMatcher = objectPattern.matcher(json);
        if (!objectMatcher.find()) return;
        Matcher entryMatcher = JSON_BOOLEAN_ENTRY.matcher(objectMatcher.group(1));
        while (entryMatcher.find()) {
            destination.put(normalizeKey(entryMatcher.group(1)), Boolean.parseBoolean(entryMatcher.group(2)));
        }
    }

    private static void appendBooleanMap(StringBuilder json, Map<String, Boolean> values) {
        json.append("{");
        boolean first = true;
        for (Map.Entry<String, Boolean> entry : values.entrySet()) {
            if (!first) json.append(", ");
            first = false;
            json.append("\n    \"").append(entry.getKey()).append("\": ").append(entry.getValue());
        }
        if (!values.isEmpty()) json.append("\n  ");
        json.append("}");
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

    /**
     * Returns the lowest level required by Cobblemon's evolution data for this
     * exact species/form. Evolutions that do not declare a LevelRequirement
     * (stones, trades, friendship-only, etc.) do not impose a level floor.
     */
    public static int getMinimumEvolutionLevel(Pokemon pokemon) {
        if (pokemon == null || pokemon.getSpecies() == null) {
            return 1;
        }

        FormData currentForm = pokemon.getForm();
        PreEvolution preEvolution = currentForm != null ? currentForm.getPreEvolution() : null;
        if (preEvolution == null) {
            preEvolution = pokemon.getSpecies().getPreEvolution();
        }
        if (preEvolution == null || preEvolution.getSpecies() == null) {
            return 1;
        }

        Species previousSpecies = preEvolution.getSpecies();
        java.util.Set<Evolution> possibleEvolutions = new java.util.LinkedHashSet<>();
        possibleEvolutions.addAll(previousSpecies.getEvolutions());
        if (preEvolution.getForm() != null) {
            possibleEvolutions.addAll(preEvolution.getForm().getEvolutions());
        }

        int lowestPathLevel = Integer.MAX_VALUE;
        boolean foundMatchingPath = false;
        boolean hasPathWithoutLevelRequirement = false;

        for (Evolution evolution : possibleEvolutions) {
            if (!matchesEvolutionResult(evolution.getResult(), pokemon)) {
                continue;
            }
            foundMatchingPath = true;

            int pathMinimum = 1;
            boolean hasLevelRequirement = false;
            for (Requirement requirement : evolution.getRequirements()) {
                if (requirement instanceof LevelRequirement levelRequirement) {
                    hasLevelRequirement = true;
                    pathMinimum = Math.max(pathMinimum, levelRequirement.getMinLevel());
                }
            }

            if (hasLevelRequirement) {
                lowestPathLevel = Math.min(lowestPathLevel, pathMinimum);
            } else {
                // If at least one valid evolution path has no level condition,
                // this species/form has no mandatory minimum level.
                hasPathWithoutLevelRequirement = true;
            }
        }

        if (!foundMatchingPath || hasPathWithoutLevelRequirement || lowestPathLevel == Integer.MAX_VALUE) {
            return 1;
        }
        return Math.max(1, lowestPathLevel);
    }

    private static boolean matchesEvolutionResult(PokemonProperties result, Pokemon target) {
        if (result == null || result.getSpecies() == null || target.getSpecies() == null) {
            return false;
        }

        Species targetSpecies = target.getSpecies();
        String resultSpecies = normalize(result.getSpecies());
        String targetName = normalize(targetSpecies.getName());
        String targetPath = normalize(targetSpecies.getResourceIdentifier().getPath());
        String targetIdentifier = normalize(targetSpecies.getResourceIdentifier().toString());

        boolean speciesMatches = resultSpecies.equals(targetName)
                || resultSpecies.equals(targetPath)
                || resultSpecies.equals(targetIdentifier);
        if (!speciesMatches) {
            return false;
        }

        String resultForm = normalize(result.getForm());
        FormData targetForm = target.getForm();
        FormData standardForm = targetSpecies.getStandardForm();
        String targetFormName = targetForm == null ? "" : normalize(targetForm.getName());
        String standardFormName = standardForm == null ? "" : normalize(standardForm.getName());

        if (!resultForm.isEmpty()) {
            return resultForm.equals(targetFormName);
        }
        // A result without an explicit form points to the species' standard form.
        return targetForm == null || targetForm == standardForm
                || targetFormName.equals(standardFormName);
    }

    private static String normalize(String value) {
        if (value == null) {
            return "";
        }
        return value.toLowerCase(java.util.Locale.ROOT).replaceAll("[^a-z0-9]", "");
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
        StringBuilder json = new StringBuilder("{\n  \"unlockedGeneration\": ")
                .append(getUnlockedGeneration(server))
                .append(",\n  \"levelCap\": ").append(levelCap == null ? "null" : levelCap)
                .append(",\n  \"specialAllEnabled\": ").append(areAllSpecialEnabled(server))
                .append(",\n  \"specialCategories\": ");
        appendBooleanMap(json, SPECIAL_CATEGORIES.getOrDefault(server, java.util.Map.of()));
        json.append(",\n  \"specialSpecies\": ");
        appendBooleanMap(json, SPECIAL_SPECIES.getOrDefault(server, java.util.Map.of()));
        json.append("\n}\n");
        try {
            Files.writeString(file, json.toString(), StandardCharsets.UTF_8);
        } catch (IOException exception) {
            System.err.println("[Cobbleverse Progression] No se pudo guardar cobbleprogress.json: " + exception.getMessage());
        }
    }
}
