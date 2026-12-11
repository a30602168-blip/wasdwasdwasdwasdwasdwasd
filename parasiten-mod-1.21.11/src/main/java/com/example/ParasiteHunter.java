package com.example;

import java.util.UUID;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.BossEvent;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

/** Der große Jäger: verfolgt einen Spieler, bis einer von beiden tot ist. */
public class ParasiteHunter extends ParasiteHost {
	private final ServerBossEvent bossBar = new ServerBossEvent(
			Component.translatable("entity.virus.parasite_hunter"), BossEvent.BossBarColor.PURPLE, BossEvent.BossBarOverlay.PROGRESS);
	private UUID prey;

	public ParasiteHunter(EntityType<? extends ParasiteHunter> type, Level level) {
		super(type, level);
		setPersistenceRequired();
	}

	public static AttributeSupplier.Builder attributes() {
		return ParasiteHost.attributes()
				.add(Attributes.SCALE, 3.0)
				.add(Attributes.MAX_HEALTH, 200)
				.add(Attributes.ATTACK_DAMAGE, 8)
				.add(Attributes.MOVEMENT_SPEED, 0.3)
				.add(Attributes.FOLLOW_RANGE, 96)
				.add(Attributes.STEP_HEIGHT, 2.0)
				.add(Attributes.KNOCKBACK_RESISTANCE, 1.0);
	}

	@Override
	protected void registerGoals() {
		goalSelector.addGoal(0, new FloatGoal(this));
		goalSelector.addGoal(1, new MeleeAttackGoal(this, 1.1, true));
	}

	@Override
	public boolean isBaby() {
		return false;
	}

	@Override
	protected void customServerAiStep(ServerLevel level) {
		super.customServerAiStep(level);
		bossBar.setProgress(getHealth() / getMaxHealth());

		if (prey == null) {
			if (level.getNearestPlayer(this, 128) instanceof ServerPlayer p && !p.isCreative() && !p.isSpectator()) {
				prey = p.getUUID();
			}
			return;
		}
		if (!(level.getPlayerByUUID(prey) instanceof ServerPlayer player)) return; // offline / andere Dimension

		if (player.isDeadOrDying()) { // Beute erledigt: Jäger verschwindet
			discard();
			return;
		}
		if (player.isCreative() || player.isSpectator()) {
			setTarget(null);
			return;
		}
		setTarget(player);

		// Zu weit weg oder abgehängt: er taucht wieder in deiner Nähe auf
		if (tickCount % 100 == 0 && distanceToSqr(player) > 48 * 48) {
			int x = player.getBlockX() + random.nextInt(33) - 16;
			int z = player.getBlockZ() + random.nextInt(33) - 16;
			int y = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
			teleportTo(x + 0.5, y, z + 0.5);
		}
	}

	@Override
	public boolean removeWhenFarAway(double distance) {
		return false;
	}

	@Override
	public void startSeenByPlayer(ServerPlayer player) {
		super.startSeenByPlayer(player);
		bossBar.addPlayer(player);
	}

	@Override
	public void stopSeenByPlayer(ServerPlayer player) {
		super.stopSeenByPlayer(player);
		bossBar.removePlayer(player);
	}

	@Override
	protected void addAdditionalSaveData(ValueOutput output) {
		super.addAdditionalSaveData(output);
		output.storeNullable("Prey", UUIDUtil.CODEC, prey);
	}

	@Override
	protected void readAdditionalSaveData(ValueInput input) {
		super.readAdditionalSaveData(input);
		prey = input.read("Prey", UUIDUtil.CODEC).orElse(null);
	}
}
