package it.bitrule.cronclux.entities.impl.line;

import cn.nukkit.level.Location;
import it.bitrule.cronclux.entities.impl.Hologram;
import it.bitrule.cronclux.entities.impl.line.provider.TextProvider;
import it.bitrule.cronclux.player.LocalPlayer;
import lombok.Getter;
import lombok.NonNull;
import lombok.Setter;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

@Getter @Setter
public final class UpdatableTextLineImpl extends HologramTextLine {

    /**
     * The viewers of the entity.
     */
    private final @NonNull Set<LocalPlayer> viewers = ConcurrentHashMap.newKeySet();

    /**
     * The last refresh timestamp.
     */
    private long lastRefreshTimestamp = 0L;
    /**
     * The delay of the update.
     */
    private long refreshDelay = 50L;

    public UpdatableTextLineImpl(long entityId, int height, double lineSpacing, @NonNull TextProvider textProvider) {
        super(entityId, height, lineSpacing, "updatable", textProvider);
    }

    /**
     * Refresh the entity data to the viewers.
     */
    public synchronized void refresh(@NonNull Hologram hologram) {
        for (LocalPlayer viewer : this.viewers) {
            LocalPlayer.syncMetadata(viewer, this.createEntityMetadata(viewer, hologram.getEntityId()), this.entityId, true, true);
        }

        this.lastRefreshTimestamp = System.currentTimeMillis();
    }

    /**
     * Check if the entity is outdated.
     * @return true if the entity is outdated
     */
    public synchronized boolean shouldRefresh() {
        return System.currentTimeMillis() - this.lastRefreshTimestamp >= this.refreshDelay;
    }

    /**
     * Renders the hologram line to the player.
     * @param location The location to render the hologram at.
     * @param localPlayer The player to render the hologram to.
     */
    public synchronized void render(@NonNull Location location, @NonNull LocalPlayer localPlayer, long entityId) {
        super.render(location, localPlayer, entityId);

        this.viewers.add(localPlayer);
    }

    /**
     * Un-render the hologram line from the player.
     * @param localPlayer The player to un-render the hologram from.
     */
    @Override
    public synchronized void unrender(@NonNull LocalPlayer localPlayer) {
        super.unrender(localPlayer);

        this.viewers.remove(localPlayer);
    }
}