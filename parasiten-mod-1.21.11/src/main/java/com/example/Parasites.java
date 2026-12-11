package com.example;

import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;

public final class Parasites {
	public static boolean isParasite(Entity e) {
		return e instanceof ParasiteHost || e instanceof ParasiteCrawler || e instanceof ParasiteHunter;
	}

	/** Parasiten greifen alle Mobs und Spieler an, aber nicht sich selbst. */
	public static boolean isPrey(LivingEntity e) {
		return (e instanceof Mob || e instanceof Player) && !isParasite(e);
	}

	public static void infect(LivingEntity e) {
		if (isPrey(e) && !e.hasEffect(ModContent.INFECTION)) {
			e.addEffect(new MobEffectInstance(ModContent.INFECTION, 200)); // 10 Sekunden
		}
	}
}
