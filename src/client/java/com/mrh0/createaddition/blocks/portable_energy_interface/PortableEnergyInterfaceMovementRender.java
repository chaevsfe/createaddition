package com.mrh0.createaddition.blocks.portable_energy_interface;

import com.mojang.blaze3d.vertex.PoseStack;
import com.zurrtum.create.catnip.animation.LerpedFloat;
import com.zurrtum.create.catnip.math.AngleHelper;
import com.zurrtum.create.client.api.behaviour.movement.MovementRenderBehaviour;
import com.zurrtum.create.client.api.behaviour.movement.MovementRenderState;
import com.zurrtum.create.client.catnip.animation.AnimationTickHolder;
import com.zurrtum.create.client.catnip.render.CachedBuffers;
import com.zurrtum.create.client.catnip.render.SuperByteBuffer;
import com.zurrtum.create.client.catnip.render.SuperByteBufferRenderState;
import com.zurrtum.create.client.content.contraptions.render.ActorVisual;
import com.zurrtum.create.client.flywheel.api.visualization.VisualizationContext;
import com.zurrtum.create.client.flywheel.api.visualization.VisualizationManager;
import com.zurrtum.create.client.foundation.virtualWorld.VirtualRenderWorld;
import com.zurrtum.create.content.contraptions.behaviour.MovementContext;

import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;

public class PortableEnergyInterfaceMovementRender implements MovementRenderBehaviour {

	@Override
	public ActorVisual createVisual(VisualizationContext context, VirtualRenderWorld world, MovementContext movementContext) {
		return new PEIActorVisual(context, world, movementContext);
	}

	@Override
	public @Nullable MovementRenderState getRenderState(Vec3 camera, Font font, MovementContext context, VirtualRenderWorld renderWorld,
		PoseStack.Pose transform, Matrix4f worldMatrix) {
		if (VisualizationManager.supportsVisualization(context.world)) return null;

		BlockState blockState = context.state;
		BlockPos pos = context.localPos;
		LerpedFloat animation = PortableEnergyInterfaceMovement.getAnimation(context);
		float progress = animation.getValue(AnimationTickHolder.getPartialTicks());
		Direction facing = blockState.getValue(PortableEnergyInterfaceBlock.FACING);
		float yRot = Mth.DEG_TO_RAD * AngleHelper.horizontalAngle(facing);
		float xRot = Mth.DEG_TO_RAD * (facing == Direction.UP ? 0 : facing == Direction.DOWN ? 180 : 90);
		int light = LevelRenderer.getLightCoords(renderWorld, pos);

		SuperByteBuffer middle = CachedBuffers.partial(PortableEnergyInterfaceRenderer.getMiddleForState(blockState, animation.settled()), blockState)
			.transform(transform)
			.translate(pos)
			.center()
			.rotateY(yRot)
			.rotateX(xRot)
			.uncenter();
		SuperByteBuffer top = CachedBuffers.partial(PortableEnergyInterfaceRenderer.getTopForState(blockState), blockState);
		SuperByteBuffer.copyTransform(middle, top);
		return new RenderState(
			middle.translate(0, progress * 0.5f + 0.375f, 0).light(light).useLevelLight(context.world, worldMatrix).extractRenderState(),
			top.translate(0, progress, 0).light(light).useLevelLight(context.world, worldMatrix).extractRenderState());
	}

	private record RenderState(SuperByteBufferRenderState middle, SuperByteBufferRenderState top) implements MovementRenderState {
		@Override
		public void submit(PoseStack matrices, SubmitNodeCollector queue) {
			middle.submit(matrices, queue);
			top.submit(matrices, queue);
		}
	}
}
