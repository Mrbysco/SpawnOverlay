package com.mrbysco.spawnoverlay.rendertype;

import net.minecraft.client.renderer.pipeline.RenderPipelines;
import net.minecraft.client.renderer.pipeline.variant.DebugPrimitiveRenderPipelineVariant;
import net.minecraft.client.renderer.rendertype.LayeringTransform;
import net.minecraft.client.renderer.rendertype.RenderSetup;
import net.minecraft.client.renderer.rendertype.RenderType;

public class SpawnRenderTypes {

	public static final RenderType TRANSLUCENT = RenderType.create(
			"spawnoverlay:translucent",
			RenderSetup.builder(
							stage -> RenderPipelines.debugPrimitive(new RenderPipelines.DebugPrimitiveParameters(DebugPrimitiveRenderPipelineVariant.QUADS, stage))
					)
					.setLayeringTransform(LayeringTransform.VIEW_OFFSET_Z_LAYERING)
					.sortOnUpload()
					.createRenderSetup()
	);

}
