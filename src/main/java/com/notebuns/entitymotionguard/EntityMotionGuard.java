package com.notebuns.entitymotionguard;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Mod(EntityMotionGuard.MOD_ID)
public final class EntityMotionGuard {
    public static final String MOD_ID = "entitymotionguard";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);
    public static final double LIMIT = Double.parseDouble(System.getProperty("entitymotionguard.limit", "512"));
    private static final long LOG_EVERY_MS = 60_000L;
    private static long lastLog;
    private static long suppressed;

    public EntityMotionGuard(IEventBus modBus) {
        LOGGER.info("Entity Motion Guard 1.0.0: movement over {} blocks per tick or non-finite is dropped", LIMIT);
    }

    public static Vec3 check(Entity entity, Vec3 movement) {
        if (sane(movement.x) && sane(movement.y) && sane(movement.z)) {
            return movement;
        }
        entity.setDeltaMovement(Vec3.ZERO);
        long now = System.currentTimeMillis();
        if (now - lastLog < LOG_EVERY_MS) {
            suppressed++;
            return Vec3.ZERO;
        }
        lastLog = now;
        LOGGER.warn("Dropped movement {} of {} {} in {} at {} {} {} (limit {} blocks per tick), controlling passenger: {}, vehicle: {}, similar drops suppressed since last report: {}",
            movement, BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType()), entity.getUUID(), entity.level().dimension().location(),
            entity.getX(), entity.getY(), entity.getZ(), LIMIT,
            describe(entity.getControllingPassenger()), describe(entity.getVehicle()), suppressed);
        suppressed = 0;
        return Vec3.ZERO;
    }

    private static boolean sane(double v) {
        return Double.isFinite(v) && Math.abs(v) <= LIMIT;
    }

    private static String describe(Entity entity) {
        if (entity == null) {
            return "none";
        }
        return BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType()) + " " + entity.getName().getString() + " " + entity.getDeltaMovement();
    }
}
