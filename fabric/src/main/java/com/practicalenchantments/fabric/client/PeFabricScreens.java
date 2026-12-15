// Fabric 客户端装配：容器界面由 MenuScreensMixin 接管，方块实体渲染器写入客户端注册表。

package com.practicalenchantments.fabric.client;

import com.practicalenchantments.client.EvolutionTableRenderer;
import com.practicalenchantments.content.EvolutionTableBlockEntity;
import net.minecraft.client.core.registries.BuiltInClientRegistries;
import net.minecraft.client.core.registries.ClientRegistries;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceKey;

public final class PeFabricScreens {
	private PeFabricScreens() {
	}

	public static void install() {
		if (EvolutionTableBlockEntity.TYPE != null) {
			ResourceKey<BlockEntityRendererProvider<?, ?>> key = ResourceKey.create(
					ClientRegistries.BLOCK_ENTITY_RENDERER,
					BuiltInRegistries.BLOCK_ENTITY_TYPE.getKey(EvolutionTableBlockEntity.TYPE));
			BlockEntityRendererProvider<EvolutionTableBlockEntity, EvolutionTableRenderer.State> provider =
					EvolutionTableRenderer::new;
			Registry.register(BuiltInClientRegistries.BLOCK_ENTITY_RENDERER, key, provider);
		}
	}
}
