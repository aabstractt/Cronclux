package it.bitrule.cronclux.entities.impl;

import cn.nukkit.entity.Entity;
import cn.nukkit.entity.data.EntityDataMap;
import cn.nukkit.entity.data.Skin;
import cn.nukkit.item.Item;
import cn.nukkit.level.Location;
import cn.nukkit.network.protocol.PlayerListPacket;
import cn.nukkit.network.protocol.RemoveEntityPacket;
import cn.nukkit.utils.ConfigSection;
import it.bitrule.cronclux.Cronclux;
import it.bitrule.cronclux.entities.AbstractEntity;
import it.bitrule.cronclux.player.LocalPlayer;
import lombok.Getter;
import lombok.NonNull;
import lombok.Setter;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

@Getter @Setter
public abstract class LivingEntity extends AbstractEntity {

    /**
     * The hand item of the entity
     */
    protected @Nullable Item handItem = null;
    /**
     * The helmet item of the entity
     */
    protected @Nullable Item helmetItem = null;
    /**
     * The chestplate item of the entity
     */
    protected @Nullable Item chestplateItem = null;
    /**
     * The leggings item of the entity
     */
    protected @Nullable Item leggingsItem = null;
    /**
     * The boots item of the entity
     */
    protected @Nullable Item bootsItem = null;

    /**
     * The skin of the entity
     */
    protected @Nullable Skin skin = null;

    /**
     * The constructor of the entity
     * @param savableId the savable id
     * @param entityId the entity id
     * @param location the location
     */
    public LivingEntity(@NonNull UUID savableId, long entityId, @NonNull Location location) {
        super(savableId, entityId, location);
    }

    /**
     * Create the entity metadata for single player
     *
     * @param localPlayer the local player
     * @return the entity metadata
     */
    public abstract @NonNull EntityDataMap createEntityMetadata(@NonNull LocalPlayer localPlayer);

    /**
     * Set the skin of the entity
     * Note: We create a new instance with new skin id
     * Because the skin id is used to identify the entity
     * If the Skin id is already used, other entities will not be rendered
     *
     * @param skin the skin
     */
    public void setSkin(@NonNull Skin skin) {
        this.skin = new Skin();
        this.skin.setSkinData(skin.getSkinData());
        this.skin.generateSkinId(this.savableId.toString() + this.entityId);
        this.skin.setCapeData(skin.getCapeData());
        this.skin.setCapeId(skin.getCapeId());
    }

    /**
     * Preload the entity
     * @param configSection the config section
     */
    public abstract void preLoad(@NonNull ConfigSection configSection);

    /**
     * Post Render is used to send the packets of entity
     * @param localPlayer the localPlayer
     */
    @Override
    public void postRender(@NonNull LocalPlayer localPlayer) {
        if (this.skin == null) {
            throw new IllegalStateException("Skin is null");
        }

        this.syncProperties();

        EntityDataMap entityDataMap = this.createEntityMetadata(localPlayer);

        localPlayer.addPackets(Cronclux.createSpawnablePackets(
                this.entityId,
                this.savableId,
                this.location,
                this.savableId.toString().substring(0, 16) + this.entityId,
                entityDataMap,
                this.skin,
                this.handItem != null ? this.handItem : Item.AIR
        ));
    }

    /**
     * After render is used to remove the entity from the player list
     * @param localPlayer the localPlayer
     */
    @Override
    public void afterRender(@NonNull LocalPlayer localPlayer) {
        if (this.skin == null) {
            throw new IllegalStateException("Skin is null");
        }

        localPlayer.addPacket(new PlayerListPacket() {{
            this.entries = new Entry[]{new Entry(
                    LivingEntity.this.savableId,
                    LivingEntity.this.entityId,
                    LivingEntity.this.savableId.toString().substring(0, 16) + LivingEntity.this.entityId,
                    LivingEntity.this.skin
            )};
            this.type = PlayerListPacket.TYPE_REMOVE;
        }});
    }

    /**
     * Post un-render is used to send the packets of entity
     * @param localPlayer the player
     */
    public void postUnrender(@NonNull LocalPlayer localPlayer) {
        localPlayer.addPacket(new RemoveEntityPacket() {{
            this.eid = LivingEntity.this.entityId;
        }});
    }

    public static @NonNull LivingEntity of(@NonNull String type, @NonNull Location location) {
        return switch (type) {
            case "human" -> new HumanEntity(UUID.randomUUID(), Entity.entityCount.getAndIncrement(), location);
            default -> throw new IllegalArgumentException("Unknown entity type: " + type);
        };
    }

    public static @NonNull Skin parseSkin(@NonNull UUID uuidParsed, byte[] skinBytes) {
        Skin skin = new Skin();
        skin.setSkinData(skinBytes);
        skin.setSkinId(uuidParsed.toString());
        skin.setFullSkinId(skin.getSkinId());

        return skin;
    }
}