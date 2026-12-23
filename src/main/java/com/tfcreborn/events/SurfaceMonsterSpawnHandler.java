package com.tfcreborn.events;

import com.tfcreborn.common.TFCRebornTags;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;

public final class SurfaceMonsterSpawnHandler
{
    private static final int MAX_SURFACE_MONSTERS = 10;
    private static final double MAX_SPAWN_RADIUS = 128.0D;

    public static boolean isSurfaceMonster(EntityType<?> entityType)
    {
        return entityType.is(TFCRebornTags.Entities.SURFACE_MONSTERS);
    }

    public static boolean canSpawnOnSurface(ServerLevel level, EntityType<?> entityType, BlockPos pos)
    {
        return isSurfaceMonster(entityType) && level.canSeeSky(pos);
    }

    public static boolean canSpawn(ServerLevel level, EntityType<?> entityType, BlockPos pos)
    {
        if (!canSpawnOnSurface(level, entityType, pos))
        {
            return false;
        }

        final int simulationDistance = level.getServer().getPlayerList().getSimulationDistance();
        final double radius = Math.min(MAX_SPAWN_RADIUS, simulationDistance * 16.0D);

        final Player player = level.getNearestPlayer(
                pos.getX() + 0.5D,
                pos.getY(),
                pos.getZ() + 0.5D,
                radius,
                false
        );

        if (player == null)
        {
            return false;
        }

        if (Math.abs(player.getY() - pos.getY()) > 64.0D)
        {
            return false;
        }

        final AABB area = new AABB(
                player.getX() - radius,
                level.getMinBuildHeight(),
                player.getZ() - radius,
                player.getX() + radius,
                level.getMaxBuildHeight(),
                player.getZ() + radius
        );

        final int surfaceMonsterCount = level.getEntitiesOfClass(
                Mob.class,
                area,
                mob -> isSurfaceMonster(mob.getType())
                        && !mob.isPersistenceRequired()
                        && !mob.requiresCustomPersistence()
        ).size();

        return surfaceMonsterCount < MAX_SURFACE_MONSTERS;
    }
}
