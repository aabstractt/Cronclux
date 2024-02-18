package it.bitrule.cronclux;

import cn.nukkit.Server;
import cn.nukkit.entity.data.EntityMetadata;
import cn.nukkit.entity.data.Skin;
import cn.nukkit.item.Item;
import cn.nukkit.level.Level;
import cn.nukkit.level.Location;
import cn.nukkit.level.Position;
import cn.nukkit.level.format.FullChunk;
import cn.nukkit.network.protocol.AddPlayerPacket;
import cn.nukkit.network.protocol.DataPacket;
import cn.nukkit.network.protocol.PlayerListPacket;
import cn.nukkit.plugin.PluginBase;
import cn.nukkit.utils.ConfigSection;
import com.google.common.collect.ImmutableMap;
import it.bitrule.cronclux.listener.PlayerJoinListener;
import it.bitrule.cronclux.listener.PlayerQuitListener;
import it.bitrule.cronclux.player.LocalPlayer;
import it.bitrule.cronclux.registry.EntityRegistry;
import it.bitrule.cronclux.registry.HologramRegistry;
import it.bitrule.plorex.server.scheduler.LocalScheduler;
import it.bitrule.plorex.shared.utils.concurrency.LocalConcurrentObjectCache;
import it.bitrule.plorex.shared.utils.concurrency.ObjectCache;
import lombok.Getter;
import lombok.NonNull;
import org.jetbrains.annotations.Nullable;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Consumer;

@Getter
public final class Cronclux extends PluginBase {

    private static @Nullable Cronclux instance = null;

    public static @NonNull Cronclux getInstance() {
        if (instance == null) {
            throw new IllegalStateException("Cronclux has not been initialized yet!");
        }

        return instance;
    }

    private final @NonNull ObjectCache<String, LocalPlayer> localPlayerObjectCache = new LocalConcurrentObjectCache<>();

    @Override
    public void onEnable() {
        instance = this;

        LocalScheduler.getInstance().schedule(
                () -> {
                    HologramRegistry.getInstance().tick();
                    EntityRegistry.getInstance().tick();
                },
                1
        );

        this.getServer().getPluginManager().registerEvents(new PlayerJoinListener(), this);
        this.getServer().getPluginManager().registerEvents(new PlayerQuitListener(), this);
    }

    public static @NonNull List<DataPacket> createSpawnablePackets(
            long entityId,
            @NonNull UUID entityUuid,
            @NonNull Location location,
            @NonNull String displayName,
            @NonNull EntityMetadata entityMetadata,
            @NonNull Skin skin,
            @NonNull Item itemInHand
    ) {
        return Arrays.asList(
                new PlayerListPacket() {{
                    Entry entry = new PlayerListPacket.Entry(
                            entityUuid,
                            entityId,
                            displayName,
                            skin
                    );
                    entry.isSubClient = false;

                    this.entries = new PlayerListPacket.Entry[]{entry};
                    this.type = PlayerListPacket.TYPE_ADD;
                }},
                new AddPlayerPacket() {{
                    this.uuid = entityUuid;
                    this.username = displayName;
                    this.entityUniqueId = entityId;
                    this.entityRuntimeId = entityId;
                    this.x = (float) location.x;
                    this.y = (float) location.y;
                    this.z = (float) location.z;
                    this.speedX = 0;
                    this.speedY = 0;
                    this.speedZ = 0;
                    this.yaw = (float) location.yaw;
                    this.pitch = (float) location.pitch;
                    this.item = itemInHand;
                    this.metadata = entityMetadata;
                }},
                new PlayerListPacket() {{
                    this.entries = new PlayerListPacket.Entry[]{new PlayerListPacket.Entry(
                            entityUuid,
                            entityId,
                            displayName,
                            skin
                    )};
                    this.type = PlayerListPacket.TYPE_REMOVE;
                }}
        );
    }

    public static @NonNull Location parseLocation(@Nullable ConfigSection configSection) {
        if (configSection == null) {
            throw new NullPointerException("Config section is null");
        }

        if (!configSection.containsKey("world")) {
            throw new IllegalArgumentException("Config section does not contain world");
        }

        String worldName = configSection.getString("world");
        if (worldName == null) {
            throw new NullPointerException("World name is null");
        }

        Level level = Server.getInstance().getLevelByName(worldName);
        if (level == null) {
            throw new NullPointerException("Level is null");
        }

        return new Location(
                configSection.getDouble("x"),
                configSection.getDouble("y"),
                configSection.getDouble("z"),
                configSection.getDouble("yaw"),
                configSection.getDouble("pitch"),
                level
        );
    }

    public static @NonNull Map<String, Object> writeLocation(@NonNull Location location) {
        return ImmutableMap.<String, Object>builder()
                .put("world", location.getLevel().getFolderName())
                .put("x", location.x)
                .put("y", location.y)
                .put("z", location.z)
                .put("yaw", location.yaw)
                .put("pitch", location.pitch)
                .build();
    }

    public static void iterateChunks(
            @NonNull Position firstCorner,
            @NonNull Position secondCorner,
            @NonNull Consumer<FullChunk> consumer
    ) {
        for (int x = firstCorner.getChunkX(); x <= secondCorner.getChunkX(); x++) {
            for (int z = firstCorner.getChunkZ(); z <= secondCorner.getChunkZ(); z++) {
                consumer.accept(firstCorner.getLevel().getChunk(x, z));
            }
        }
    }
}