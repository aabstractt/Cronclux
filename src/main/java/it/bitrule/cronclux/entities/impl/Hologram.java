package it.bitrule.cronclux.entities.impl;

import cn.nukkit.Player;
import cn.nukkit.entity.Entity;
import cn.nukkit.entity.data.EntityMetadata;
import cn.nukkit.entity.data.Vector3fEntityData;
import cn.nukkit.level.Location;
import cn.nukkit.math.Vector3f;
import cn.nukkit.network.protocol.DataPacket;
import cn.nukkit.network.protocol.SetEntityLinkPacket;
import cn.nukkit.utils.SerializedImage;
import it.bitrule.cronclux.entities.AbstractEntity;
import it.bitrule.cronclux.entities.impl.line.HologramTextLine;
import it.bitrule.cronclux.entities.impl.line.UpdatableTextLineImpl;
import it.bitrule.cronclux.player.LocalPlayer;
import lombok.NonNull;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class Hologram extends AbstractEntity {

    /**
     * The line spacing of the hologram
     */
    public final static double LINE_SPACING = 0.30;

    /**
     * The skin data of the hologram
     */
    public final static SerializedImage SKIN_DATA = SerializedImage.fromLegacy(new byte[8192]);

    /**
     * The lines of the hologram
     */
    private final @NonNull Set<HologramTextLine> hologramTextLines = ConcurrentHashMap.newKeySet();
    /**
     * The tracked lines of the hologram
     */
    private final @NonNull Set<UpdatableTextLineImpl> trackedLines = ConcurrentHashMap.newKeySet();
    /**
     * The entity id of the mounting
     */
    private long entityIdMounting = -1;

    public Hologram(@NonNull UUID savableId, long entityId, @NonNull Location location) {
        super(savableId, entityId, location);
    }

    /**
     * Create a new hologram
     * @param location the location
     * @return the hologram
     */
    public static @NonNull Hologram create(@NonNull Location location) {
        return new Hologram(UUID.randomUUID(), Entity.entityCount++, location);
    }

    /**
     * Add a line to the hologram
     * @param hologramTextLine the line
     */
    public void insertLine(@NonNull HologramTextLine hologramTextLine) {
        this.hologramTextLines.add(hologramTextLine);

        if (!(hologramTextLine instanceof UpdatableTextLineImpl)) return;

        this.trackedLines.add((UpdatableTextLineImpl) hologramTextLine);
    }

    /**
     * This is called after adding the player to the viewers
     * Usually used to send the packets of the entity
     *
     * @param localPlayer the local player
     */
    @Override
    protected void postRender(@NonNull LocalPlayer localPlayer) {
        for (HologramTextLine hologramTextLine : this.hologramTextLines) {
            hologramTextLine.render(this.location.clone(), localPlayer, this.entityId);
        }
    }

    /**
     * This is called after send the packets to the player
     * Usually used to remove the entity from the PlayerList
     *
     * @param localPlayer the local player
     */
    @Override
    protected void afterRender(@NonNull LocalPlayer localPlayer) {
        for (HologramTextLine hologramTextLine : this.hologramTextLines) {
            hologramTextLine.afterRender(localPlayer);
        }

        if (this.entityIdMounting == -1 || this.hologramTextLines.size() > 1) return;

        Entity source = this.location.getLevel().getEntity(this.entityIdMounting);
        if (!(source instanceof Player) || !((Player) source).isOnline()) {
            throw new IllegalStateException("Source player is not online");
        }

        SetEntityLinkPacket packet = new SetEntityLinkPacket();
        packet.vehicleUniqueId = this.entityIdMounting;
        packet.type = SetEntityLinkPacket.TYPE_RIDE;
        packet.immediate = 1;

        for (HologramTextLine hologramTextLine : this.hologramTextLines) {
            packet.riderUniqueId = hologramTextLine.getEntityId();
        }

        localPlayer.addPacket(packet);

        EntityMetadata entityMetadata = HologramTextLine.defaultDataProperties();
        entityMetadata.put(new Vector3fEntityData(Entity.DATA_RIDER_SEAT_POSITION, new Vector3f(0, source.getEyeHeight() + 0.15f)));

        LocalPlayer.syncMetadata(localPlayer, entityMetadata, packet.riderUniqueId, true, false);
    }

    /**
     * This is called after removing the player from the viewers
     * Usually used to send the packets of the entity
     *
     * @param localPlayer the local player
     */
    @Override
    protected void postUnrender(@NonNull LocalPlayer localPlayer) {
        for (HologramTextLine hologramTextLine : this.hologramTextLines) {
            hologramTextLine.unrender(localPlayer);
        }
    }

    /**
     * This is called after unrender entity from all viewers
     */
    @Override
    protected void postUnload() {
        this.hologramTextLines.clear();
        this.trackedLines.clear();
    }

    /**
     * Move the entity to the target location
     * @param target the target location
     */
    public void move(@NonNull Location target) {
        if (!target.isValid()) {
            throw new IllegalArgumentException("Target location is not valid");
        }

        double diffX = target.x - this.location.x;
        double diffY = target.y - this.location.y;
        double diffZ = target.z - this.location.z;

        if (diffX == 0.0 && diffY == 0.0 && diffZ == 0.0) return;

        this.location = target.clone();

        List<DataPacket> packets = new ArrayList<>();
        for (HologramTextLine hologramTextLine : this.hologramTextLines) {
            packets.add(hologramTextLine.move(this.location.clone()));
        }

        for (LocalPlayer localPlayer : this.getViewers()) {
            localPlayer.addPackets(packets);
            localPlayer.flushQueue();
        }
    }

    /**
     * Mount the main text line to the source player
     * @param source the source player
     */
    public void mount(@NonNull Player source) {
        if (this.hologramTextLines.size() > 1) {
            throw new IllegalStateException("Hologram has more than one line");
        }

        if (this.entityIdMounting != -1) {
            throw new IllegalStateException("Hologram is already mounted");
        }

        this.entityIdMounting = source.getId();
    }

    /**
     * Tick the entity
     */
    @Override
    public void tick() {
        super.tick();

        for (UpdatableTextLineImpl trackedLine : this.trackedLines) {
            if (!trackedLine.shouldRefresh()) continue;

            trackedLine.refresh(this);
        }
    }
}