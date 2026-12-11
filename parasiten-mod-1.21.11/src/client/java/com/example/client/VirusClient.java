package com.example.client;

import com.example.ModContent;
import com.example.Virus;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.SpiderRenderer;
import net.minecraft.client.renderer.entity.ZombieRenderer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.entity.state.ZombieRenderState;
import net.minecraft.resources.Identifier;
import com.example.ParasiteCrawler;

public class VirusClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		EntityRendererRegistry.register(ModContent.HOST, HostRenderer::new);
		EntityRendererRegistry.register(ModContent.HUNTER, HostRenderer::new);
		EntityRendererRegistry.register(ModContent.CRAWLER, CrawlerRenderer::new);
	}

	private static class HostRenderer extends ZombieRenderer {
		HostRenderer(EntityRendererProvider.Context context) {
			super(context);
		}

		@Override
		public Identifier getTextureLocation(ZombieRenderState state) {
			return Virus.id("textures/entity/parasite_host.png");
		}
	}

	private static class CrawlerRenderer extends SpiderRenderer<ParasiteCrawler> {
		CrawlerRenderer(EntityRendererProvider.Context context) {
			super(context);
		}

		@Override
		public Identifier getTextureLocation(LivingEntityRenderState state) {
			return Virus.id("textures/entity/parasite_crawler.png");
		}
	}
}
