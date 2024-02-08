package it.bitrule.cronclux.entities.impl;

import cn.nukkit.entity.Entity;
import cn.nukkit.level.Location;
import cn.nukkit.network.protocol.DataPacket;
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
     * The skin data of the hologram
     */
    public final static SerializedImage SKIN_DATA = SerializedImage.fromLegacy(new byte[8192]);

    /**
     * The lines of the hologram
     */
    private final @NonNull Set<HologramTextLine> hologramLines = ConcurrentHashMap.newKeySet();
    /**
     * The tracked lines of the hologram
     */
    private final @NonNull Set<UpdatableTextLineImpl> trackedLines = ConcurrentHashMap.newKeySet();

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
    public void addLine(@NonNull HologramTextLine hologramTextLine) {
        this.hologramLines.add(hologramTextLine);

        if (hologramTextLine instanceof UpdatableTextLineImpl) {
            this.trackedLines.add((UpdatableTextLineImpl) hologramTextLine);
        }
    }

    /**
     * Add lines to the hologram
     * @param hologramTextLines the lines
     */
    public void addLines(@NonNull HologramTextLine... hologramTextLines) {
        for (HologramTextLine hologramTextLine : hologramTextLines) {
            this.addLine(hologramTextLine);
        }
    }

    /**
     * This is called after adding the player to the viewers
     * Usually used to send the packets of the entity
     *
     * @param localPlayer the local player
     */
    @Override
    protected void postRender(@NonNull LocalPlayer localPlayer) {
        for (HologramTextLine hologramTextLine : this.hologramLines) {
            hologramTextLine.render(this.location.clone(), localPlayer);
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
        for (HologramTextLine hologramTextLine : this.hologramLines) {
            hologramTextLine.afterRender(localPlayer);
        }
    }

    /**
     * This is called after removing the player from the viewers
     * Usually used to send the packets of the entity
     *
     * @param localPlayer the local player
     */
    @Override
    protected void postUnrender(@NonNull LocalPlayer localPlayer) {
        for (HologramTextLine hologramTextLine : this.hologramLines) {
            hologramTextLine.unrender(localPlayer);
        }
    }

    /**
     * This is called after unrender entity from all viewers
     */
    @Override
    protected void postUnload() {
        this.hologramLines.clear();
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

        this.location = target.clone();

        List<DataPacket> packets = new ArrayList<>();
        for (HologramTextLine hologramTextLine : this.hologramLines) {
            packets.add(hologramTextLine.move(this.location.clone()));
        }

        for (LocalPlayer localPlayer : this.getViewers()) {
            localPlayer.addPackets(packets);
            localPlayer.flushQueue();
        }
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