package com.mrh0.createaddition.event;

import com.mrh0.createaddition.energy.network.WireGraph;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerChunkEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLevelEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.chunk.LevelChunk;

public class GameEvents {

	public static void initCommon() {
		ServerTickEvents.START_LEVEL_TICK.register(GameEvents::levelTickEvent);
		ServerChunkEvents.CHUNK_LOAD.register(GameEvents::chunkLoadEvent);
		ServerLevelEvents.UNLOAD.register(GameEvents::unloadEvent);
	}

	public static void levelTickEvent(ServerLevel level) {
		WireGraph.tick(level);
	}

	public static void chunkLoadEvent(ServerLevel level, LevelChunk chunk, boolean generated) {
		WireGraph.chunkLoaded(level, chunk);
	}

	public static void unloadEvent(MinecraftServer server, ServerLevel level) {
		WireGraph.levelUnloaded(level);
	}
}
