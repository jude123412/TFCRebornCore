package com.tfcreborn.mixin.common.minecraft;

import com.tfcreborn.events.SurfaceMonsterSpawnHandler;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.random.WeightedRandomList;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.level.NaturalSpawner;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.MobSpawnSettings;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.chunk.LevelChunk;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(NaturalSpawner.class)
public abstract class NaturalSpawnerMixin
{
    @Unique
    private static final ThreadLocal<Boolean> tfcreborn$surfacePass =
            ThreadLocal.withInitial(() -> false);

    @Redirect(
            method = "createState",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/entity/Entity;getClassification(Z)Lnet/minecraft/world/entity/MobCategory;"
            )
    )
    private static MobCategory tfcreborn$excludeSurfaceMonsters(Entity entity, boolean forSpawnCount)
    {
        if (SurfaceMonsterSpawnHandler.isSurfaceMonster(entity.getType()))
        {
            return MobCategory.MISC;
        }

        return entity.getClassification(forSpawnCount);
    }

    @Inject(
            method = "mobsAt",
            at = @At("RETURN"),
            cancellable = true
    )
    private static void tfcreborn$filterSurfaceMonsters(
            ServerLevel level,
            StructureManager structureManager,
            ChunkGenerator generator,
            MobCategory category,
            BlockPos pos,
            Holder<Biome> biome,
            CallbackInfoReturnable<WeightedRandomList<MobSpawnSettings.SpawnerData>> cir
    )
    {
        if (category != MobCategory.MONSTER)
        {
            return;
        }

        final boolean surfacePass = tfcreborn$surfacePass.get();

        final List<MobSpawnSettings.SpawnerData> entries = cir.getReturnValue()
                .unwrap()
                .stream()
                .filter(entry ->
                        SurfaceMonsterSpawnHandler.isSurfaceMonster(entry.type) == surfacePass
                )
                .toList();

        cir.setReturnValue(WeightedRandomList.create(entries));
    }

    @Inject(
            method = "spawnForChunk",
            at = @At("TAIL")
    )
    private static void tfcreborn$spawnSurfaceMonsters(
            ServerLevel level,
            LevelChunk chunk,
            NaturalSpawner.SpawnState spawnState,
            boolean spawnFriendlies,
            boolean spawnMonsters,
            boolean forcedDespawn,
            CallbackInfo ci
    )
    {
        if (!spawnMonsters)
        {
            return;
        }

        tfcreborn$surfacePass.set(true);

        try
        {
            NaturalSpawner.spawnCategoryForChunk(
                    MobCategory.MONSTER,
                    level,
                    chunk,
                    (entityType, pos, spawnChunk) ->
                            SurfaceMonsterSpawnHandler.canSpawn(level, entityType, pos),
                    (mob, spawnChunk) ->
                    {
                    }
            );
        }
        finally
        {
            tfcreborn$surfacePass.remove();
        }
    }
}
