package com.example;

import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;

public class ModContent {
	public static Block PARASITE_BLOCK;
	public static Holder<MobEffect> INFECTION;
	public static EntityType<ParasiteHost> HOST;
	public static EntityType<ParasiteCrawler> CRAWLER;
	public static EntityType<ParasiteHunter> HUNTER;

	public static void init() {
		ResourceKey<Block> blockKey = ResourceKey.create(Registries.BLOCK, Virus.id("parasite_block"));
		PARASITE_BLOCK = Registry.register(BuiltInRegistries.BLOCK, blockKey, new ParasiteBlock(
				BlockBehaviour.Properties.of().setId(blockKey).strength(1.5f).randomTicks().sound(SoundType.SCULK)));

		ResourceKey<Item> itemKey = ResourceKey.create(Registries.ITEM, Virus.id("parasite_block"));
		Item item = Registry.register(BuiltInRegistries.ITEM, itemKey,
				new BlockItem(PARASITE_BLOCK, new Item.Properties().setId(itemKey).useBlockDescriptionPrefix()));
		ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.BUILDING_BLOCKS).register(entries -> entries.accept(item));

		INFECTION = Registry.registerForHolder(BuiltInRegistries.MOB_EFFECT, Virus.id("infection"), new InfectionEffect());

		HOST = entity("parasite_host", EntityType.Builder.of(ParasiteHost::new, MobCategory.MONSTER).sized(0.6f, 1.95f));
		CRAWLER = entity("parasite_crawler", EntityType.Builder.of(ParasiteCrawler::new, MobCategory.MONSTER).sized(1.4f, 0.9f));
		HUNTER = entity("parasite_hunter", EntityType.Builder.of(ParasiteHunter::new, MobCategory.MONSTER).sized(0.6f, 1.95f).clientTrackingRange(16));

		FabricDefaultAttributeRegistry.register(HOST, ParasiteHost.attributes());
		FabricDefaultAttributeRegistry.register(CRAWLER, ParasiteCrawler.attributes());
		FabricDefaultAttributeRegistry.register(HUNTER, ParasiteHunter.attributes());
	}

	private static <T extends Entity> EntityType<T> entity(String name, EntityType.Builder<T> builder) {
		ResourceKey<EntityType<?>> key = ResourceKey.create(Registries.ENTITY_TYPE, Virus.id(name));
		return Registry.register(BuiltInRegistries.ENTITY_TYPE, key, builder.build(key));
	}
}
