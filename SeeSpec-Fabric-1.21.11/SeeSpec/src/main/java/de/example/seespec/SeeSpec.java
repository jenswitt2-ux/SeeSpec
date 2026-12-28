package de.example.seespec;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.commands.Commands;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

public class SeeSpec implements ModInitializer {
    private final Set<UUID> viewers = new HashSet<>();

    @Override
    public void onInitialize() {
        CommandRegistrationCallback.EVENT.register((dispatcher, access, env) ->
                dispatcher.register(Commands.literal("seespec")
                        .requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS))
                        .executes(ctx -> {
                            ServerPlayer p = ctx.getSource().getPlayerOrException();
                            boolean on = !viewers.remove(p.getUUID());
                            if (on) viewers.add(p.getUUID());
                            p.displayClientMessage(Component.literal(on ? "SeeSpec an" : "SeeSpec aus"), false);
                            return 1;
                        })));

        ServerTickEvents.END_SERVER_TICK.register(server -> {
            if (server.getTickCount() % 5 != 0) return;
            for (UUID id : viewers) {
                ServerPlayer viewer = server.getPlayerList().getPlayer(id);
                if (viewer == null) continue;

                List<String> names = new ArrayList<>();
                for (ServerPlayer target : server.getPlayerList().getPlayers()) {
                    if (target == viewer || !target.isSpectator()) continue;
                    names.add(target.getScoreboardName());
                    if (target.level() == viewer.level()) {
                        viewer.level().sendParticles(viewer, ParticleTypes.END_ROD, true, true,
                                target.getX(), target.getY() + 1, target.getZ(),
                                5, 0.2, 0.5, 0.2, 0);
                    }
                }
                if (!names.isEmpty()) {
                    viewer.displayClientMessage(
                            Component.literal("Spectator: " + String.join(", ", names)), true);
                }
            }
        });
    }
}
