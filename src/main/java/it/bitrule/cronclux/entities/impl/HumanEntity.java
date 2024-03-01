package it.bitrule.cronclux.entities.impl;

import cn.nukkit.entity.Entity;
import cn.nukkit.entity.data.EntityMetadata;
import cn.nukkit.level.Location;
import cn.nukkit.utils.ConfigSection;
import it.bitrule.cronclux.player.LocalPlayer;
import it.bitrule.cronclux.registry.EntityRegistry;
import lombok.NonNull;
import lombok.Setter;

import javax.annotation.Nullable;
import java.util.UUID;

@Setter
public final class HumanEntity extends LivingEntity {

    /**
     * The hologram of the entity
     */
    private @Nullable Hologram hologram;

    /**
     * If the entity is invisible
     */
    private boolean invisible = false;

    /**
     * The constructor of the entity
     *
     * @param savableId the savable id
     * @param entityId  the entity id
     * @param location  the location
     */
    public HumanEntity(@NonNull UUID savableId, long entityId, @NonNull Location location) {
        super(savableId, entityId, location);
    }

    /**
     * Preload the entity
     * @param configSection the config section
     */
    @Override
    public void preLoad(@NonNull ConfigSection configSection) {
        this.setSkin(parseSkin(this.savableId, (byte[]) configSection.get("skin_bytes")));
        this.setRenderDistance(configSection.getInt("render_distance"));
    }

    @Override
    public @NonNull EntityMetadata createEntityMetadata(@NonNull LocalPlayer player) {
        EntityMetadata entityMetadata = new EntityMetadata();
        entityMetadata.putString(Entity.DATA_NAMETAG, "");

        EntityRegistry.setDataFlag(entityMetadata, Entity.DATA_FLAGS, Entity.DATA_FLAG_INVISIBLE, this.invisible);

        return entityMetadata;
    }

    /**
     * Post Render is used to send the packets of entity
     * @param localPlayer the localPlayer
     */
    @Override
    public void postRender(@NonNull LocalPlayer localPlayer) {
        super.postRender(localPlayer);

        if (this.hologram == null) return;

        this.hologram.render(localPlayer);
    }

    /**
     * Post un-render is used to send the packets of entity
     * @param localPlayer the player
     */
    @Override
    public void postUnrender(@NonNull LocalPlayer localPlayer) {
        super.postUnrender(localPlayer);

        if (this.hologram == null) return;

        this.hologram.unrender(localPlayer);
    }

    /**
     * Post unload is used to reset the cache on other child entities
     */
    @Override
    public void postUnload() {
        if (this.hologram == null) return;

        this.hologram.unload();
    }

    @Override
    public void move(@NonNull Location target) {
        super.move(target);

        if (this.hologram == null) return;

        this.hologram.move(target);
    }
}