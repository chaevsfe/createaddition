package com.mrh0.createaddition.blocks.portable_energy_interface;

import com.mrh0.createaddition.config.CACommonConfig;
import com.mrh0.createaddition.transfer.EnergyTransferable;
import com.zurrtum.create.content.contraptions.AbstractContraptionEntity;
import com.zurrtum.create.content.contraptions.Contraption;
import com.zurrtum.create.content.contraptions.actors.psi.PortableStorageInterfaceBlockEntity;
import net.fabricmc.fabric.api.transfer.v1.transaction.TransactionContext;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;
import team.reborn.energy.api.EnergyStorage;

public class PortableEnergyInterfaceBlockEntity extends PortableStorageInterfaceBlockEntity implements EnergyTransferable {

	protected final InterfaceEnergyHandler capability = new InterfaceEnergyHandler();

	public PortableEnergyInterfaceBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
		super(type, pos, state);
	}

	private EnergyStorage getConnectedStorage() {
		if (!(connectedEntity instanceof AbstractContraptionEntity entity)) return EnergyStorage.EMPTY;
		Contraption contraption = entity.getContraption();
		EnergyStorage storage = contraption == null ? null : PortableEnergyManager.get(contraption);
		return storage == null ? EnergyStorage.EMPTY : storage;
	}

	@Override
	public @Nullable EnergyStorage getEnergyStorage(@Nullable Direction side) {
		return capability;
	}

	public float getConnectionDistance() {
		return distance;
	}

	public @Nullable Entity getConnectedEntity() {
		return connectedEntity;
	}

	public int getTransferTimer() {
		return transferTimer;
	}

	public long getEnergy() {
		return capability.getAmount();
	}

	public long getCapacity() {
		return capability.getCapacity();
	}

	public class InterfaceEnergyHandler implements EnergyStorage {

		@Override
		public long insert(long maxAmount, TransactionContext transaction) {
			if (!PortableEnergyInterfaceBlockEntity.this.canTransfer()) return 0;
			maxAmount = Math.min(maxAmount, CACommonConfig.COMMON.PEI_MAX_INPUT.get());
			long received = getConnectedStorage().insert(maxAmount, transaction);
			if (received != 0) transaction.addOuterCloseCallback(result -> {
				if (result.wasCommitted()) keepAlive();
			});
			return received;
		}

		@Override
		public long extract(long maxAmount, TransactionContext transaction) {
			if (!PortableEnergyInterfaceBlockEntity.this.canTransfer()) return 0;
			maxAmount = Math.min(maxAmount, CACommonConfig.COMMON.PEI_MAX_OUTPUT.get());
			long extracted = getConnectedStorage().extract(maxAmount, transaction);
			if (extracted != 0) transaction.addOuterCloseCallback(result -> {
				if (result.wasCommitted()) keepAlive();
			});
			return extracted;
		}

		@Override
		public long getAmount() {
			return getConnectedStorage().getAmount();
		}

		@Override
		public long getCapacity() {
			return getConnectedStorage().getCapacity();
		}

		public void keepAlive() {
			PortableEnergyInterfaceBlockEntity.this.onContentTransferred();
		}
	}
}
