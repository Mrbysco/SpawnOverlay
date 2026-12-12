package com.mrbysco.spawnoverlay;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mrbysco.spawnoverlay.config.OverlayConfig;
import com.mrbysco.spawnoverlay.keybind.KeybindHandler;
import com.mrbysco.spawnoverlay.keybind.ModKeymaps;
import com.mrbysco.spawnoverlay.network.SetKnownStructurePayload;
import com.mrbysco.spawnoverlay.optimizer.OptimizerInstance;
import com.mrbysco.spawnoverlay.optimizer.OptimizerPoller;
import com.mrbysco.spawnoverlay.overlay.OverlayColor;
import com.mrbysco.spawnoverlay.overlay.OverlayInstance;
import com.mrbysco.spawnoverlay.overlay.OverlayPoller;
import com.mrbysco.spawnoverlay.render.OptimizerRenderer;
import com.mrbysco.spawnoverlay.render.OverlayRenderer;
import com.mrbysco.spawnoverlay.structure.StructureData;
import fuzs.forgeconfigapiport.fabric.api.v6.ConfigRegistry;
import fuzs.forgeconfigapiport.fabric.api.v6.ModConfigEvents;
import fuzs.forgeconfigapiport.fabric.api.v6.client.ConfigScreenFactoryRegistry;
import fuzs.forgeconfigapiport.fabric.fml.config.ModConfig;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.world.phys.Vec3;

public class SpawnOverlayClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		ConfigRegistry.INSTANCE.register(Reference.MOD_ID, ModConfig.Type.CLIENT, OverlayConfig.clientSpec);
		ModConfigEvents.loading(Reference.MOD_ID).register(this::onLoadConfig);
		ModConfigEvents.reloading(Reference.MOD_ID).register(this::onLoadConfig);
		ConfigScreenFactoryRegistry.INSTANCE.register(Reference.MOD_ID);

		ClientLifecycleEvents.CLIENT_STARTED.register(client -> {
			setup();
			OverlayColor.updateColors();
		});

		LevelRenderEvents.COLLECT_SUBMITS.register(context -> {
			SubmitNodeCollector nodeCollector = context.submitNodeCollector();
			PoseStack poseStack = context.poseStack();
			Vec3 camera = context.levelState().cameraRenderState.pos;

			OverlayRenderer.submitCustomGeometry(nodeCollector, poseStack, camera);
			OptimizerRenderer.submitCustomGeometry(nodeCollector, poseStack, camera);
		});

		ClientTickEvents.END_CLIENT_TICK.register(KeybindHandler::onKeyPress);

		KeyMappingHelper.registerKeyMapping(ModKeymaps.TOGGLE_RENDER);
		KeyMappingHelper.registerKeyMapping(ModKeymaps.TOGGLE_OPTIMIZER);
		KeyMappingHelper.registerKeyMapping(ModKeymaps.TOGGLE_STRUCTURE_MODE);

		ClientPlayNetworking.registerGlobalReceiver(SetKnownStructurePayload.ID, (payload, context) -> {
			StructureData.setKnownStructure(payload.structure().orElse(null), payload.boxes().orElse(null));
		});
	}

	private void setup() {
		OverlayInstance.poller = new OverlayPoller();
		OverlayInstance.startPolling();

		OptimizerInstance.poller = new OptimizerPoller();
		OptimizerInstance.startPolling();
	}

	private void onLoadConfig(ModConfig config) {
		Reference.LOGGER.debug("Loaded Spawn Overlay's config file {}", config.getFileName());
		OverlayColor.updateColors();
	}
}
