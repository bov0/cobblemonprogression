package es.cobbleverse.progression;

import com.cobblemon.mod.common.api.events.CobblemonEvents;
import com.cobblemon.mod.common.api.spawning.spawner.PlayerSpawner;
import com.cobblemon.mod.common.entity.pokemon.PokemonEntity;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.world.ServerWorld;

public final class CobbleverseProgression implements ModInitializer {
    @Override
    public void onInitialize() {
        ServerLifecycleEvents.SERVER_STARTED.register(ProgressionManager::load);
        ServerLifecycleEvents.SERVER_STOPPING.register(ProgressionManager::unload);
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) ->
                ProgressionCommands.register(dispatcher));

        // PlayerSpawner represents Cobblemon's natural world spawning around players.
        // Trainer teams, commands and other spawn sources are deliberately left untouched.
        CobblemonEvents.ENTITY_SPAWN.subscribe(event -> {
            if (!(event.getEntity() instanceof PokemonEntity pokemon)) {
                return;
            }
            if (!(event.getSpawner() instanceof PlayerSpawner)) {
                return;
            }
            if (!(pokemon.getWorld() instanceof ServerWorld world)) {
                return;
            }

            MinecraftServer server = world.getServer();
            int generation = ProgressionManager.getGeneration(pokemon);
            if (generation > ProgressionManager.getUnlockedGeneration(server)) {
                event.cancel();
                return;
            }

            // Legendary, mythical and Ultra Beast species are disabled by default.
            if (!ProgressionManager.isSpecialAllowed(server, pokemon.getPokemon())) {
                event.cancel();
                return;
            }

            // Reject evolved species below the level required by Cobblemon's
            // actual evolution data. This only applies to natural PlayerSpawner spawns.
            int minimumEvolutionLevel = ProgressionManager.getMinimumEvolutionLevel(pokemon.getPokemon());
            int generatedLevel = pokemon.getPokemon().getLevel();
            if (generatedLevel < minimumEvolutionLevel) {
                event.cancel();
                return;
            }

            // Apply the configured cap without creating an impossible level:
            // if the cap is below the species' evolution minimum, reject the spawn.
            Integer levelCap = ProgressionManager.getLevelCap(server);
            if (levelCap != null) {
                if (levelCap < minimumEvolutionLevel) {
                    event.cancel();
                    return;
                }
                if (generatedLevel > levelCap) {
                    pokemon.getPokemon().setLevel(levelCap);
                }
            }
        });
    }
}
