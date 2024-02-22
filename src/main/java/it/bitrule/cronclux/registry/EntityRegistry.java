package it.bitrule.cronclux.registry;

import cn.nukkit.entity.EntityHuman;
import cn.nukkit.entity.data.ByteEntityData;
import cn.nukkit.entity.data.EntityMetadata;
import cn.nukkit.entity.data.LongEntityData;
import it.bitrule.cronclux.entities.impl.LivingEntity;
import it.bitrule.plorex.shared.utils.concurrency.LocalConcurrentObjectCache;
import it.bitrule.plorex.shared.utils.concurrency.ObjectCache;
import lombok.Getter;
import lombok.NonNull;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

public final class EntityRegistry {

    @Getter private final static @NonNull EntityRegistry instance = new EntityRegistry();

    /**
     * The hologram object cache
     */
    private final @NonNull ObjectCache<UUID, LivingEntity> livingEntityObjectCache = new LocalConcurrentObjectCache<>();

    /**
     * Add an active livingEntity
     * @param livingEntity the livingEntity
     */
    public void addLivingEntity(@NonNull LivingEntity livingEntity) {
        this.livingEntityObjectCache.add(livingEntity.getSavableId(), livingEntity);
    }

    /**
     * Remove an active hologram
     * @param uuid the uuid
     */
    public void removeLivingEntity(@NonNull UUID uuid) {
        LivingEntity livingEntity = this.livingEntityObjectCache.remove(uuid);
        if (livingEntity == null) return;

        livingEntity.unload();
    }

    public @Nullable LivingEntity getEntityById(long entityId) {
        for (LivingEntity livingEntity : this.livingEntityObjectCache.values()) {
            if (livingEntity.getEntityId() != entityId) continue;

            return livingEntity;
        }

        return null;
    }

    public void tick() {
        this.livingEntityObjectCache.values().forEach(LivingEntity::tick);
    }

    public static void setDataFlag(@NonNull EntityMetadata entityMetadata, int propertyId, int id, boolean value) {
        if (getDataFlag(entityMetadata, propertyId, id) == value) return;

        if (propertyId == EntityHuman.DATA_PLAYER_FLAGS) {
            byte flags = (byte)entityMetadata.getLong(propertyId);
            flags = (byte)(flags ^ 1 << id);
            entityMetadata.put(new ByteEntityData(propertyId, flags));
        } else {
            long flags = entityMetadata.getLong(propertyId);
            flags ^= 1L << id;
            entityMetadata.put(new LongEntityData(propertyId, flags));
        }
    }

    public static boolean getDataFlag(@NonNull EntityMetadata entityMetadata, int propertyId, int id) {
        return ((propertyId == EntityHuman.DATA_PLAYER_FLAGS ? (long)(entityMetadata.getByte(propertyId) & 255) : entityMetadata.getLong(propertyId)) & 1L << id) > 0L;
    }
}