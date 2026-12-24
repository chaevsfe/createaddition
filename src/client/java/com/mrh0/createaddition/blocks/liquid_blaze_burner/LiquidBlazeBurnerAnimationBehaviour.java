package com.mrh0.createaddition.blocks.liquid_blaze_burner;

import com.zurrtum.create.client.flywheel.api.visualization.VisualizationManager;
import com.zurrtum.create.client.foundation.blockEntity.behaviour.animation.AnimationBehaviour;

public class LiquidBlazeBurnerAnimationBehaviour extends AnimationBehaviour<LiquidBlazeBurnerBlockEntity> {

	public LiquidBlazeBurnerAnimationBehaviour(LiquidBlazeBurnerBlockEntity be) {
		super(be);
	}

	@Override
	public void tickAnimation() {
		if (!VisualizationManager.supportsVisualization(blockEntity.getLevel()))
			LiquidBlazeBurnerRenderer.tickAnimation(blockEntity);
	}
}
