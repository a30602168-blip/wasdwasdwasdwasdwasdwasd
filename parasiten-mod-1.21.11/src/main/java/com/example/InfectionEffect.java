package com.example;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

public class InfectionEffect extends MobEffect {
	public InfectionEffect() {
		super(MobEffectCategory.HARMFUL, 0x050505);
	}

	@Override
	public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
		return duration == 1 || duration % 40 == 0;
	}

	@Override
	public boolean applyEffectTick(ServerLevel level, LivingEntity entity, int amplifier) {
		if (entity instanceof Player) {
			// Spieler verwandeln sich nicht, sie nehmen Schaden (Milch heilt)
			entity.hurtServer(level, level.damageSources().magic(), 1.0f);
		} else if (Parasites.isPrey(entity) && entity.getMaxHealth() <= 100) { // Bosse sind immun
			var type = entity.getBbHeight() < 1.5f ? ModContent.CRAWLER : ModContent.HOST;
			// Verwandlung erst am Ende der 10 Sekunden
			var effect = entity.getEffect(ModContent.INFECTION);
			if (effect != null && effect.getDuration() <= 1
					&& type.spawn(level, entity.blockPosition(), EntitySpawnReason.CONVERSION) != null) {
				entity.discard();
			}
		}
		return true;
	}
}
