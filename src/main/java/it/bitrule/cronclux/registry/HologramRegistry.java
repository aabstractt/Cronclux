package it.bitrule.cronclux.registry;

import cn.nukkit.entity.Entity;
import cn.nukkit.utils.ConfigSection;
import it.bitrule.cronclux.Cronclux;
import it.bitrule.cronclux.entities.impl.Hologram;
import it.bitrule.stray.common.utils.concurrency.ConcurrentObjectCache;
import it.bitrule.stray.common.utils.concurrency.ObjectCache;
import lombok.Getter;
import lombok.NonNull;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

public final class HologramRegistry {

    @Getter private final static @NonNull HologramRegistry instance = new HologramRegistry();

    /**
     * The hologram object cache
     */
    private final @NonNull ObjectCache<UUID, Hologram> hologramObjectCache = new ConcurrentObjectCache<>();

    /**
     * Start the hologram controller
     * @param configSection the config section
     */
    public void loadAll(@Nullable ConfigSection configSection) {
        if (configSection == null) {
            Cronclux.getInstance().getLogger().info("No holograms to load");

            return;
        }

        for (String id : configSection.getKeys(false)) {
            ConfigSection secondarySection = configSection.getSection(id);
            if (secondarySection == null) continue;

            this.addActiveHologram(this.parseHologram(secondarySection));
        }
    }

    /**
     * Add an active hologram
     * @param hologram the hologram
     */
    public void addActiveHologram(@NonNull Hologram hologram) {
        this.hologramObjectCache.add(hologram.getSavableId(), hologram);
    }

    /**
     * Remove an active hologram
     * @param uuid the uuid
     */
    public void removeActiveHologram(@NonNull UUID uuid) {
        Hologram hologram = this.hologramObjectCache.remove(uuid);
        if (hologram == null) return;

        hologram.unload();
    }

    public @Nullable Hologram getHologramByEntityId(long entityId) {
        for (Hologram hologram : this.hologramObjectCache.values()) {
            if (hologram.getEntityId() != entityId) continue;

            return hologram;
        }

        return null;
    }

    public @NonNull Hologram parseHologram(@NonNull ConfigSection configSection) {
        Hologram hologram = new Hologram(
                UUID.randomUUID(),
                Entity.entityCount.getAndIncrement(),
                Cronclux.parseLocation(configSection.getSection("location"))
        );

        ConfigSection linesSection = configSection.getSection("lines");
        if (linesSection == null) return hologram;

        for (String lineId : linesSection.getKeys(false)) {
            ConfigSection lineSection = linesSection.getSection(lineId);
            if (lineSection == null) continue;

            hologram.insertLine(HologramTextRegistry.getInstance().parseTextLine(lineSection));
        }

        hologram.setRenderDistance(50);

        return hologram;
    }

    public void tick() {
        this.hologramObjectCache.values().forEach(Hologram::tick);
    }
}