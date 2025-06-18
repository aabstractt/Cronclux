package it.bitrule.cronclux.registry;

import it.bitrule.cronclux.entities.impl.ItemEntity;
import it.bitrule.cronclux.entities.impl.LivingEntity;
import it.bitrule.stray.common.utils.concurrency.ConcurrentObjectCache;
import it.bitrule.stray.common.utils.concurrency.ObjectCache;
import lombok.Getter;
import lombok.NonNull;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

public final class EntityRegistry {

    @Getter private final static @NonNull EntityRegistry instance = new EntityRegistry();

    /**
     * The hologram object cache
     */
    private final @NonNull ObjectCache<UUID, LivingEntity> livingEntityObjectCache = new ConcurrentObjectCache<>();
    /**
     * The item object cache
     */
    private final @NonNull ObjectCache<UUID, ItemEntity> itemObjectCache = new ConcurrentObjectCache<>();

    /**
     * Add an active livingEntity
     * @param livingEntity the livingEntity
     */
    public void addLivingEntity(@NonNull LivingEntity livingEntity) {
        this.livingEntityObjectCache.add(livingEntity.getSavableId(), livingEntity);
    }

    public void addItemEntity(@NonNull ItemEntity itemEntity) {
        this.itemObjectCache.add(itemEntity.getSavableId(), itemEntity);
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

    public void removeItemEntity(@NonNull UUID uuid) {
        ItemEntity itemEntity = this.itemObjectCache.remove(uuid);
        if (itemEntity == null) return;

        itemEntity.unload();
    }

    public @Nullable LivingEntity getEntityById(long entityId) {
        for (LivingEntity livingEntity : this.livingEntityObjectCache.values()) {
            if (livingEntity.getEntityId() != entityId) continue;

            return livingEntity;
        }

        return null;
    }

    public @Nullable ItemEntity getItemEntityById(long entityId) {
        return this.itemObjectCache.find(itemEntity -> itemEntity.getEntityId() == entityId).orElse(null);
    }

    public void tick() {
        this.livingEntityObjectCache.values().forEach(LivingEntity::tick);
        this.itemObjectCache.values().forEach(ItemEntity::tick);
    }
}