package es.cobbleverse.progression;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import net.minecraft.command.CommandSource;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.text.Text;

import java.util.LinkedHashMap;
import java.util.Map;

import static net.minecraft.server.command.CommandManager.argument;
import static net.minecraft.server.command.CommandManager.literal;

public final class ProgressionCommands {
    private static final Map<String, Integer> REGIONS = new LinkedHashMap<>();

    static {
        REGIONS.put("johto", 2);
        REGIONS.put("hoenn", 3);
        REGIONS.put("sinnoh", 4);
        REGIONS.put("teselia", 5);
        REGIONS.put("unova", 5);
        REGIONS.put("kalos", 6);
        REGIONS.put("alola", 7);
        REGIONS.put("galar", 8);
        REGIONS.put("hisui", 8);
        REGIONS.put("paldea", 9);
    }

    private ProgressionCommands() {
    }

    public static void register(CommandDispatcher<ServerCommandSource> dispatcher) {
        dispatcher.register(literal("cobbleprogress")
                .requires(source -> source.hasPermissionLevel(2))
                .then(literal("status").executes(context -> {
                    var server = context.getSource().getServer();
                    int generation = ProgressionManager.getUnlockedGeneration(server);
                    Integer levelCap = ProgressionManager.getLevelCap(server);
                    String capText = levelCap == null ? "sin límite" : String.valueOf(levelCap);
                    context.getSource().sendFeedback(() -> Text.literal(
                            "[Cobbleverse] Desbloqueado hasta " + regionName(generation)
                                    + " (Gen " + generation + "). Nivel máximo de spawn natural: " + capText
                                    + ". Pokémon especiales globalmente: "
                                    + (ProgressionManager.areAllSpecialEnabled(server) ? "habilitados" : "bloqueados") + "."), false);
                    return 1;
                }))
                .then(literal("unlock")
                        .then(argument("region", StringArgumentType.word())
                                .suggests((context, builder) -> CommandSource.suggestMatching(REGIONS.keySet(), builder))
                                .executes(context -> {
                                    String region = StringArgumentType.getString(context, "region").toLowerCase();
                                    Integer generation = REGIONS.get(region);
                                    if (generation == null) {
                                        context.getSource().sendError(Text.literal(
                                                "Región desconocida. Usa: johto, hoenn, sinnoh, teselia, unova, kalos, alola, galar, hisui o paldea."));
                                        return 0;
                                    }
                                    int previous = ProgressionManager.getUnlockedGeneration(context.getSource().getServer());
                                    ProgressionManager.unlock(context.getSource().getServer(), generation);
                                    int current = ProgressionManager.getUnlockedGeneration(context.getSource().getServer());
                                    if (current == previous) {
                                        context.getSource().sendFeedback(() -> Text.literal(
                                                "[Cobbleverse] Esa región ya está desbloqueada. Progreso actual: " + regionName(current) + "."), false);
                                    } else {
                                        context.getSource().sendFeedback(() -> Text.literal(
                                                "[Cobbleverse] Región desbloqueada: " + regionName(generation) + ". Ahora pueden aparecer Pokémon hasta Gen " + current + "."), true);
                                    }
                                    return 1;
                                })))
                .then(literal("levelcap")
                        .then(argument("level", IntegerArgumentType.integer(1, 100))
                                .executes(context -> {
                                    int level = IntegerArgumentType.getInteger(context, "level");
                                    ProgressionManager.setLevelCap(context.getSource().getServer(), level);
                                    context.getSource().sendFeedback(() -> Text.literal(
                                            "[Cobbleverse] Nivel máximo de los spawns naturales establecido en " + level + "."), true);
                                    return 1;
                                }))
                        .then(literal("off").executes(context -> {
                            ProgressionManager.clearLevelCap(context.getSource().getServer());
                            context.getSource().sendFeedback(() -> Text.literal(
                                    "[Cobbleverse] Límite de nivel de los spawns naturales desactivado."), true);
                            return 1;
                        })))
                .then(literal("special")
                        .then(literal("status").executes(context -> {
                            var server = context.getSource().getServer();
                            context.getSource().sendFeedback(() -> Text.literal(
                                    "[Cobbleverse] Pokémon especiales: " +
                                    (ProgressionManager.areAllSpecialEnabled(server) ? "TODOS habilitados" : "bloqueados por defecto") +
                                    ". Categorías: legendary, mythical, ultra_beast. Los ajustes individuales tienen prioridad."), false);
                            return 1;
                        }))
                        .then(literal("all")
                                .then(literal("on").executes(context -> {
                                    ProgressionManager.setAllSpecial(context.getSource().getServer(), true);
                                    context.getSource().sendFeedback(() -> Text.literal(
                                            "[Cobbleverse] Todos los Pokémon legendarios, míticos y Ultraentes habilitados."), true);
                                    return 1;
                                }))
                                .then(literal("off").executes(context -> {
                                    ProgressionManager.setAllSpecial(context.getSource().getServer(), false);
                                    context.getSource().sendFeedback(() -> Text.literal(
                                            "[Cobbleverse] Todos los Pokémon especiales bloqueados. Se han borrado excepciones anteriores."), true);
                                    return 1;
                                })))
                        .then(literal("category")
                                .then(argument("category", StringArgumentType.word())
                                        .suggests((context, builder) -> CommandSource.suggestMatching(
                                                java.util.List.of("legendary", "mythical", "ultra_beast"), builder))
                                        .then(literal("on").executes(context -> {
                                            String category = StringArgumentType.getString(context, "category");
                                            ProgressionManager.setSpecialCategory(context.getSource().getServer(), category, true);
                                            context.getSource().sendFeedback(() -> Text.literal(
                                                    "[Cobbleverse] Categoría " + category + " habilitada."), true);
                                            return 1;
                                        }))
                                        .then(literal("off").executes(context -> {
                                            String category = StringArgumentType.getString(context, "category");
                                            ProgressionManager.setSpecialCategory(context.getSource().getServer(), category, false);
                                            context.getSource().sendFeedback(() -> Text.literal(
                                                    "[Cobbleverse] Categoría " + category + " bloqueada."), true);
                                            return 1;
                                        }))
                                        .then(literal("default").executes(context -> {
                                            String category = StringArgumentType.getString(context, "category");
                                            ProgressionManager.clearSpecialCategory(context.getSource().getServer(), category);
                                            context.getSource().sendFeedback(() -> Text.literal(
                                                    "[Cobbleverse] Categoría " + category + " vuelve a heredar el ajuste global."), true);
                                            return 1;
                                        }))))
                        .then(literal("pokemon")
                                .then(argument("species", StringArgumentType.word())
                                        .then(literal("on").executes(context -> {
                                            String species = StringArgumentType.getString(context, "species");
                                            ProgressionManager.setSpecialSpecies(context.getSource().getServer(), species, true);
                                            context.getSource().sendFeedback(() -> Text.literal(
                                                    "[Cobbleverse] Excepción individual: " + species + " habilitado."), true);
                                            return 1;
                                        }))
                                        .then(literal("off").executes(context -> {
                                            String species = StringArgumentType.getString(context, "species");
                                            ProgressionManager.setSpecialSpecies(context.getSource().getServer(), species, false);
                                            context.getSource().sendFeedback(() -> Text.literal(
                                                    "[Cobbleverse] Excepción individual: " + species + " bloqueado."), true);
                                            return 1;
                                        }))
                                        .then(literal("default").executes(context -> {
                                            String species = StringArgumentType.getString(context, "species");
                                            ProgressionManager.clearSpecialSpecies(context.getSource().getServer(), species);
                                            context.getSource().sendFeedback(() -> Text.literal(
                                                    "[Cobbleverse] " + species + " vuelve a heredar el ajuste de su categoría."), true);
                                            return 1;
                                        })))))
                .then(literal("reset").executes(context -> {
                    ProgressionManager.reset(context.getSource().getServer());
                    context.getSource().sendFeedback(() -> Text.literal(
                            "[Cobbleverse] Progresión reiniciada. Solo Kanto (Gen 1) está desbloqueado. El límite de nivel no ha cambiado."), true);
                    return 1;
                })));
    }

    private static String regionName(int generation) {
        return switch (generation) {
            case 1 -> "Kanto";
            case 2 -> "Johto";
            case 3 -> "Hoenn";
            case 4 -> "Sinnoh";
            case 5 -> "Teselia / Unova";
            case 6 -> "Kalos";
            case 7 -> "Alola";
            case 8 -> "Galar / Hisui";
            case 9 -> "Paldea";
            default -> "desconocido";
        };
    }
}
