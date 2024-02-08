package it.bitrule.cronclux.entities;

import cn.nukkit.Player;
import cn.nukkit.entity.Entity;
import cn.nukkit.level.Location;
import cn.nukkit.network.protocol.MovePlayerPacket;
import com.google.common.collect.Sets;
import it.bitrule.cronclux.Cronclux;
import it.bitrule.cronclux.player.LocalPlayer;
import lombok.Data;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import org.jetbrains.annotations.Nullable;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import java.util.function.Predicate;

@RequiredArgsConstructor @Data
public abstract class AbstractEntity {

    /**
     * The id savable
     */
    protected final @NonNull UUID savableId;
    /**
     * The entity id
     */
    protected final long entityId;

    // TODO: Metadata

    /**
     * The location of the entity
     */
    protected @NonNull Location location;

    /**
     * The predicate to render the entity
     */
    protected @Nullable Predicate<LocalPlayer> renderPredicate;
    /**
     * The render distance of the entity
     */
    protected int renderDistance = 0;

    /**
     * Entity is visible to the player
     */
    protected boolean visible = false;

    /**
     * The viewers of the entity
     */
    protected final @NonNull Set<LocalPlayer> viewers = Sets.newConcurrentHashSet();


    /**
     * Move the entity to the target location
     * @param target the target location
     */
    public void move(@NonNull Location target) {
        if (!target.isValid()) {
            throw new IllegalArgumentException("Target location is not valid");
        }

        MovePlayerPacket packet = new MovePlayerPacket();

        packet.eid = this.entityId;
        packet.x = (float) target.x;
        packet.y = (float) target.y;
        packet.z = (float) target.z;
        packet.yaw = (float) target.getYaw();
        packet.headYaw = (float) target.getYaw();
        packet.pitch = (float) target.getPitch();
        packet.mode = MovePlayerPacket.MODE_NORMAL;
        packet.onGround = target.getLevelBlock().getId() != 0;
        packet.ridingEid = 0;
        packet.frame = 0;

        this.location = target;

        for (LocalPlayer localPlayer : this.viewers) {
            localPlayer.toNukkitPlayer().ifPresent(player -> player.dataPacket(packet));
        }
    }

    /**
     * Refresh the entity
     * @param runnable the runnable
     */
    public void refresh(@NonNull Runnable runnable) {
        Set<LocalPlayer> viewersCopy = new HashSet<>(this.viewers);

        try {
            this.unload();

            runnable.run();
        } finally {
            viewersCopy.forEach(this::render);
            viewersCopy.clear();
        }
    }

    /**
     * Render the entity for the local player
     *
     * @param localPlayer the local player
     */
    public void render(@NonNull LocalPlayer localPlayer) {
        if (this.renderPredicate == null) {
            throw new IllegalStateException("Render predicate is null");
        }

        if (!this.renderPredicate.test(localPlayer)) return;
        if (this.viewers.stream().anyMatch(lazyLocalPlayer -> lazyLocalPlayer.getXuid().equals(localPlayer.getXuid()))) return;

        try {
            this.viewers.add(localPlayer);

            this.postRender(localPlayer);
        } catch (Exception e) {
            Cronclux.getInstance().getLogger().error("Error while rendering entity", e);
        }

        localPlayer.flushQueue();

        this.afterRender(localPlayer);

        localPlayer.flushQueue();
    }

    /**
     * This is called after adding the player to the viewers
     * Usually used to send the packets of the entity
     *
     * @param localPlayer the local player
     */
    protected abstract void postRender(@NonNull LocalPlayer localPlayer);

    /**
     * This is called after send the packets to the player
     * Usually used to remove the entity from the PlayerList
     * @param localPlayer the local player
     */
    protected abstract void afterRender(@NonNull LocalPlayer localPlayer);

    /**
     * Hide the entity for the local player
     *
     * @param localPlayer the local player
     */
    public void unrender(@NonNull LocalPlayer localPlayer) {
        if (!this.viewers.removeIf(lazyLocalPlayer -> lazyLocalPlayer.getXuid().equals(localPlayer.getXuid()))) return;

        try {
            this.postUnrender(localPlayer);
        } catch (Exception e) {
            Cronclux.getInstance().getLogger().error("Error while unrendering entity", e);
        }

        localPlayer.flushQueue();
    }

    /**
     * This is called after removing the player from the viewers
     * Usually used to send the packets of the entity
     *
     * @param localPlayer the local player
     */
    protected abstract void postUnrender(@NonNull LocalPlayer localPlayer);

    /**
     * Unload the entity
     */
    public void unload() {
        for (LocalPlayer localPlayer : this.viewers) {
            this.unrender(localPlayer);
        }

        try {
            this.postUnload();
        } catch (Exception e) {
            Cronclux.getInstance().getLogger().error("Error while unloading entity", e);
        } finally {
            this.viewers.clear();
        }
    }

    /**
     * This is called after unrender entity from all viewers
     */
    protected abstract void postUnload();

    /**
     * Check if the entity can render for the local player
     * @param localPlayer the local player
     * @return true if the entity can render for the local player
     */
    public boolean canRenderFor(@NonNull LocalPlayer localPlayer) {
        Player nukkitPlayer = localPlayer.toNukkitPlayer().orElse(null);
        if (nukkitPlayer == null || !nukkitPlayer.isOnline() || nukkitPlayer.isClosed()) return false;

        return this.renderDistance >= nukkitPlayer.distance(this.getLocation()) && (this.renderPredicate == null || this.renderPredicate.test(localPlayer));
    }

    /**
     * Set the render condition of the entity
     * @param predicate the predicate
     */
    public void setRenderCondition(@NonNull Predicate<LocalPlayer> predicate) {
        this.renderPredicate = predicate;
    }

    /**
     * Iterate all viewers and check if that can be rendered for the viewer
     * If not, un-render it because is outside bounding box
     * @return amount of players removed
     */
    public int hideForAllOutside() {
        int count = 0;

        for (LocalPlayer localPlayer : this.getViewers()) {
            if (this.canRenderFor(localPlayer)) continue;

            try {
                this.unrender(localPlayer);
            } catch (Exception e) {
                Cronclux.getInstance().getLogger().warning(String.format(
                        "Error while un-rendering %s for %s [%s]",
                        this.getSavableId(),
                        localPlayer.getName(),
                        this.getLocation().getLevel().getName()
                ), e);
            } finally {
                count++;
            }
        }

        return count;
    }

    /**
     * Tick the entity
     */
    public void tick() {
        int count = this.hideForAllOutside();
        if (count > 0) {
            Cronclux.getInstance().getLogger().info(String.format(
                    "Removed %d entities from %s [%s]",
                    count,
                    this.getSavableId(),
                    this.getLocation().getLevel().getName()
            ));
        }

        Cronclux.iterateChunks(
                this.getLocation().clone().add(-this.getRenderDistance(), 0, -this.getRenderDistance()),
                this.getLocation().clone().add(this.getRenderDistance(), 0, this.getRenderDistance()),
                fullChunk -> {
                    if (fullChunk == null) {
                        Cronclux.getInstance().getLogger().warning(String.format(
                                "Chunk is null for %s [%s]",
                                this.getSavableId(),
                                this.getLocation().getLevel().getName()
                        ));

                        return;
                    }

                    for (Entity entity : fullChunk.getEntities().values()) {
                        if (!(entity instanceof Player)) continue;

                        Cronclux.getInstance()
                                .getLocalPlayerObjectCache()
                                .findById(((Player) entity).getLoginChainData().getXUID())
                                .ifPresent(localPlayer -> {
                                    if (!this.canRenderFor(localPlayer)) return;

                                    this.render(localPlayer);
                                });
                    }
                });
    }

    public void syncProperties() {
//        for (LocalPlayer localPlayer : this.viewers) {
//            if (this.canRenderFor(localPlayer)) {
//                Metadatable.syncMetadata(localPlayer, this, true, true);
//            }
//        }
    }
}
