package com.example;

import net.fabricmc.api.ModInitializer;
import net.minecraft.resources.Identifier;

public class Virus implements ModInitializer {
	public static final String MOD_ID = "virus";

	@Override
	public void onInitialize() {
		ModContent.init();
		Invasion.init();
	}

	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}
}
