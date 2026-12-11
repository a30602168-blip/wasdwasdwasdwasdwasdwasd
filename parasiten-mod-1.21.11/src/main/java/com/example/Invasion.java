package com.example;

import com.mojang.brigadier.Command;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;

public class Invasion {
	/** Gilt bis zum Neustart der Welt bzw. des Servers. */
	public static boolean spreading = true;

	public static void init() {
		ServerTickEvents.END_WORLD_TICK.register(level -> {
			if (level.dimension() != Level.OVERWORLD || !spreading) return;
			long time = level.getGameTime();
			// Erster Meteor nach 3 Minuten, danach alle 2 Minecraft-Tage
			if (time % 48000 == 3600) randomPlayerEvent(level, true);
			// Alle 10 Minuten: 30 % Chance auf den Jäger
			if (time % 12000 == 11999 && level.getRandom().nextFloat() < 0.3f
					&& level.getEntities(ModContent.HUNTER, e -> true).isEmpty()) {
				randomPlayerEvent(level, false);
			}
		});

		CommandRegistrationCallback.EVENT.register((dispatcher, access, env) -> dispatcher.register(
				Commands.literal("parasit")
						.requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS))
						.then(Commands.literal("meteor").executes(c -> {
							meteor(c.getSource().getLevel(), BlockPos.containing(c.getSource().getPosition()).offset(20, 0, 0));
							return Command.SINGLE_SUCCESS;
						}))
						.then(Commands.literal("jaeger").executes(c -> {
							hunter(c.getSource().getLevel(), BlockPos.containing(c.getSource().getPosition()).offset(15, 0, 0));
							return Command.SINGLE_SUCCESS;
						}))
						.then(Commands.literal("stop").executes(c -> toggle(c.getSource(), false)))
						.then(Commands.literal("start").executes(c -> toggle(c.getSource(), true)))));
	}

	private static int toggle(CommandSourceStack source, boolean value) {
		spreading = value;
		source.sendSuccess(() -> Component.literal("Parasiten-Ausbreitung: " + (value ? "AN" : "AUS")), true);
		return Command.SINGLE_SUCCESS;
	}

	private static void randomPlayerEvent(ServerLevel level, boolean meteor) {
		var players = level.players().stream().filter(p -> !p.isCreative() && !p.isSpectator()).toList();
		if (players.isEmpty()) return;
		ServerPlayer player = players.get(level.getRandom().nextInt(players.size()));
		int distance = meteor ? 60 : 25;
		double angle = level.getRandom().nextDouble() * Math.PI * 2;
		BlockPos pos = player.blockPosition().offset((int) (Math.cos(angle) * distance), 0, (int) (Math.sin(angle) * distance));
		if (meteor) meteor(level, pos);
		else hunter(level, pos);
	}

	private static BlockPos surface(ServerLevel level, BlockPos pos) {
		level.getChunk(pos); // Chunk laden, sonst stimmt die Höhe nicht
		return new BlockPos(pos.getX(), level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, pos.getX(), pos.getZ()), pos.getZ());
	}

	private static void meteor(ServerLevel level, BlockPos pos) {
		BlockPos center = surface(level, pos).below();
		// Explosion ohne Blockschaden, danach bleibt ein schwarzer Klumpen
		level.explode(null, center.getX(), center.getY() + 2, center.getZ(), 4.0f, Level.ExplosionInteraction.NONE);
		for (BlockPos p : BlockPos.betweenClosed(center.offset(-2, -2, -2), center.offset(2, 2, 2))) {
			if (p.distSqr(center) <= 6 && !level.getBlockState(p).hasBlockEntity() && level.getBlockState(p).getDestroySpeed(level, p) >= 0) {
				level.setBlockAndUpdate(p, ModContent.PARASITE_BLOCK.defaultBlockState());
			}
		}
		broadcast(level, "Etwas ist vom Himmel gefallen... bei X " + center.getX() + " Z " + center.getZ());
	}

	private static void hunter(ServerLevel level, BlockPos pos) {
		BlockPos spawn = surface(level, pos);
		if (ModContent.HUNTER.spawn(level, spawn, EntitySpawnReason.EVENT) != null) {
			level.playSound(null, spawn, SoundEvents.WITHER_SPAWN, SoundSource.HOSTILE, 4.0f, 0.5f);
			broadcast(level, "Der Jäger hat deine Spur gefunden.");
		}
	}

	private static void broadcast(ServerLevel level, String text) {
		level.players().forEach(p -> p.displayClientMessage(Component.literal("§5" + text), false));
	}
}
