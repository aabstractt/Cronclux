package it.bitrule.cronclux.entities.impl;

import cn.nukkit.Server;
import cn.nukkit.entity.Entity;
import cn.nukkit.entity.data.EntityDataMap;
import cn.nukkit.entity.data.EntityFlag;
import cn.nukkit.item.Item;
import cn.nukkit.level.Location;
import cn.nukkit.network.protocol.AddItemEntityPacket;
import cn.nukkit.network.protocol.MoveEntityAbsolutePacket;
import cn.nukkit.network.protocol.RemoveEntityPacket;
import it.bitrule.cronclux.entities.AbstractEntity;
import it.bitrule.cronclux.player.LocalPlayer;
import lombok.NonNull;
import lombok.Setter;
import org.jetbrains.annotations.Nullable;

import java.util.Optional;
import java.util.UUID;

@Setter
public final class ItemEntity extends AbstractEntity {

    /**
     * The hologram of the entity
     */
    private @Nullable Hologram hologram;

    /**
     * The item of the entity
     */
    private @Nullable Item item;

    public ItemEntity(@NonNull Location location) {
        super(UUID.randomUUID(), Entity.entityCount.getAndIncrement(), location);
    }

    /**
     * Get the item of the entity
     * @return the item of the entity
     */
    public @Nullable Item getItem() {
        return this.item;
    }

    /**
     * This is called after adding the player to the viewers
     * Usually used to send the packets of the entity
     *
     * @param localPlayer the local player
     */
    @Override
    protected void postRender(@NonNull LocalPlayer localPlayer) {
        if (item == null) {
            throw new IllegalStateException("Item cannot be null");
        }

        EntityDataMap entityDataMap = new EntityDataMap();
        entityDataMap.setFlag(EntityFlag.HAS_GRAVITY, false);

        AddItemEntityPacket addEntity = new AddItemEntityPacket();
        addEntity.entityUniqueId = this.entityId;
        addEntity.entityRuntimeId = this.entityId;
        addEntity.x = (float)this.location.x;
        addEntity.y = (float)this.location.y;
        addEntity.z = (float)this.location.z;
        addEntity.speedX = 0;
        addEntity.speedY = 0;
        addEntity.speedZ = 0;
        addEntity.entityData = entityDataMap;
        addEntity.item = this.item;

        localPlayer.addPacket(addEntity);

        if (this.hologram == null) return;

        this.hologram.render(localPlayer);
    }

    /**
     * This is called after send the packets to the player
     * Usually used to remove the entity from the PlayerList
     *
     * @param localPlayer the local player
     */
    @Override
    protected void afterRender(@NonNull LocalPlayer localPlayer) {}

    /**
     * This is called after removing the player from the viewers
     * Usually used to send the packets of the entity
     *
     * @param localPlayer the local player
     */
    @Override
    protected void postUnrender(@NonNull LocalPlayer localPlayer) {
        localPlayer.addPacket(new RemoveEntityPacket() {{
            this.eid = ItemEntity.this.entityId;
        }});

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
        MoveEntityAbsolutePacket pk = new MoveEntityAbsolutePacket();
        pk.eid = this.entityId;
        pk.x = this.location.x;
        pk.y = this.location.y;
        pk.z = this.location.z;
        pk.headYaw = this.location.yaw;
        pk.pitch = this.location.pitch;
        pk.yaw = this.location.yaw;
        pk.teleport = false;
        pk.onGround = false;
        Server.broadcastPacket(
                this.viewers.stream()
                        .map(LocalPlayer::toNukkitPlayer)
                        .filter(Optional::isPresent)
                        .map(Optional::get)
                        .toArray(cn.nukkit.Player[]::new)
                ,
                pk);

        if (this.hologram == null) return;

        this.hologram.move(target);
    }
}