package com.mrh0.createaddition.sound;

import java.util.function.Predicate;
import java.util.function.ToDoubleFunction;

import com.mrh0.createaddition.sound.CASoundScapes.AmbienceGroup;
import com.zurrtum.create.api.behaviour.BlockEntityBehaviour;
import com.zurrtum.create.foundation.blockEntity.SmartBlockEntity;
import com.zurrtum.create.foundation.blockEntity.behaviour.BehaviourType;

public class CAAudioBehaviour<T extends SmartBlockEntity> extends BlockEntityBehaviour<T> {

	public static final BehaviourType<CAAudioBehaviour<?>> TYPE = new BehaviourType<>();

	private final AmbienceGroup group;
	private final Predicate<T> active;
	private final ToDoubleFunction<T> pitch;

	public CAAudioBehaviour(T be, AmbienceGroup group, Predicate<T> active, ToDoubleFunction<T> pitch) {
		super(be);
		this.group = group;
		this.active = active;
		this.pitch = pitch;
	}

	@Override
	public void tick() {
		super.tick();
		if (!active.test(blockEntity))
			return;
		CASoundScapes.play(group, getPos(), (float) pitch.applyAsDouble(blockEntity));
	}

	@Override
	public BehaviourType<?> getType() {
		return TYPE;
	}
}
