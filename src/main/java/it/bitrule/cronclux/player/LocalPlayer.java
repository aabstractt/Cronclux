package it.bitrule.cronclux.player;

import cn.nukkit.Player;
import cn.nukkit.Server;
import cn.nukkit.entity.data.EntityMetadata;
import cn.nukkit.network.protocol.DataPacket;
import cn.nukkit.network.protocol.SetEntityDataPacket;
import lombok.*;

import java.util.Collection;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

@RequiredArgsConstructor @Data @ToString @EqualsAndHashCode
public final class LocalPlayer {

    private final @NonNull String xuid;
    private final @NonNull String name;

    private final @NonNull Set<DataPacket> pendingPackets = ConcurrentHashMap.newKeySet();

    public @NonNull Optional<Player> toNukkitPlayer() {
        return Optional.ofNullable(Server.getInstance().getPlayerExact(this.name));
    }

    public void addPacket(@NonNull DataPacket packet) {
        this.pendingPackets.add(packet);
    }

    public void addPackets(@NonNull Collection<DataPacket> packets) {
        this.pendingPackets.addAll(packets);
    }

    public synchronized void flushQueue() {
        this.toNukkitPlayer()
                .filter(Player::isOnline)
                .ifPresent(player -> {
                    Server.getInstance().batchPackets(
                            new Player[]{player},
                            this.pendingPackets.toArray(DataPacket[]::new),
                            false
                    );

                    this.pendingPackets.clear();
                });
    }

    /**
     * Update the entity metadata
     * @param entityId the entity id
     * @param entityMetadata the entity metadata
     * @param force if the update should be forced
     */
    public static void syncMetadata(@NonNull LocalPlayer localPlayer, @NonNull EntityMetadata entityMetadata, long entityId, boolean force, boolean send) {
        boolean requireUpdate = false;

//        if (abstractEntity.invisible != entityMetadata.getDataFlag(Entity.DATA_FLAGS, Entity.DATA_FLAG_INVISIBLE)) {
//            dataProperties.setDataFlag(Entity.DATA_FLAGS, Entity.DATA_FLAG_INVISIBLE, abstractEntity.invisible);
//
//            requireUpdate = true;
//        }

        if (!requireUpdate && !force) return;

        SetEntityDataPacket entityDataPacket = new SetEntityDataPacket();
        entityDataPacket.eid = entityId;
        entityDataPacket.metadata = entityMetadata;

        localPlayer.addPacket(entityDataPacket);

        if (!send) return;

        localPlayer.flushQueue();
    }
}