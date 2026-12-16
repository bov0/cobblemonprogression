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

            // Only natural PlayerSpawner Pokémon receive the configurable level cap.
            Integer levelCap = ProgressionManager.getLevelCap(server);
            if (levelCap != null && pokemon.getPokemon().getLevel() > levelCap) {
                pokemon.getPokemon().setLevel(levelCap);
            }
        });
    }
}
