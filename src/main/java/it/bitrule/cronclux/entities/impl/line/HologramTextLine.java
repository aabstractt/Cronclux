package it.bitrule.cronclux.entities.impl.line;

import cn.nukkit.entity.Entity;
import cn.nukkit.entity.data.EntityMetadata;
import cn.nukkit.entity.data.FloatEntityData;
import cn.nukkit.entity.data.LongEntityData;
import cn.nukkit.entity.data.Skin;
import cn.nukkit.item.Item;
import cn.nukkit.level.Location;
import cn.nukkit.network.protocol.MovePlayerPacket;
import cn.nukkit.network.protocol.PlayerListPacket;
import cn.nukkit.network.protocol.RemoveEntityPacket;
import it.bitrule.cronclux.Cronclux;
import it.bitrule.cronclux.entities.impl.Hologram;
import it.bitrule.cronclux.entities.impl.line.provider.TextProvider;
import it.bitrule.cronclux.player.LocalPlayer;
import lombok.Data;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;

import java.util.UUID;

@RequiredArgsConstructor @Data
public abstract class HologramTextLine {

    /**
     * The savable id of the entity.
     */
    protected final @NonNull UUID savableId = UUID.randomUUID();
    /**
     * The id of the entity.
     */
    protected final long entityId;

    /**
     * The height of the entity.
     */
    protected final int height;
    /**
     * The line spacing of the entity.
     */
    protected final double lineSpacing;
    /**
     * The original name of the entity.
     */
    protected final @NonNull String originalName;

    protected final @NonNull TextProvider textProvider;

    /**
     * Get the text for the hologram line.
     * @param localPlayer the player to get the text for.
     * @return the text for the hologram line.
     */
    protected @NonNull String getTextFor(@NonNull LocalPlayer localPlayer, long entityId) {
        return this.textProvider.provide(localPlayer, entityId);
    }

    /**
     * Renders the hologram line to the player.
     * @param location the location
     * @param localPlayer the player to render the hologram to.
     */
    public void render(@NonNull Location location, @NonNull LocalPlayer localPlayer, long entityId) {
        Skin skin = new Skin();
        skin.setSkinData(Hologram.SKIN_DATA);
        skin.generateSkinId(this.savableId.toString() + this.entityId);

        localPlayer.addPackets(Cronclux.createSpawnablePackets(
                this.entityId,
                this.savableId,
                location.add(0, this.lineSpacing * this.height, 0),
                this.getTextFor(localPlayer, entityId),
                this.createEntityMetadata(localPlayer, entityId),
                skin,
                Item.AIR_ITEM
        ));
    }

    /**
     * After render is used to remove the entity from the player list
     * @param localPlayer the localPlayer
     */
    public void afterRender(@NonNull LocalPlayer localPlayer) {
        Skin skin = new Skin();
        skin.setSkinData(Hologram.SKIN_DATA);
        skin.generateSkinId(this.savableId.toString() + this.entityId);

        localPlayer.addPacket(new PlayerListPacket() {{
            this.entries = new PlayerListPacket.Entry[]{new PlayerListPacket.Entry(
                    HologramTextLine.this.savableId,
                    HologramTextLine.this.entityId,
                    HologramTextLine.this.savableId.toString().substring(0, 16) + HologramTextLine.this.entityId,
                    skin
            )};
            this.type = PlayerListPacket.TYPE_REMOVE;
        }});
    }

    /**
     * Un-render the hologram line from the player.
     * @param localPlayer The player to un-render the hologram from.
     */
    public void unrender(@NonNull LocalPlayer localPlayer) {
        localPlayer.addPacket(new RemoveEntityPacket() {{
            this.eid = HologramTextLine.this.entityId;
        }});
    }

    /**
     * Move the text line to the new hologram location
     */
    public @NonNull MovePlayerPacket move(@NonNull Location location) {
        MovePlayerPacket packet = new MovePlayerPacket();

        packet.eid = this.entityId;
        packet.x = (float) location.x;
        packet.y = (float) (location.y + (this.lineSpacing * this.height));
        packet.z = (float) location.z;
        packet.yaw = (float) location.getYaw();
        packet.headYaw = (float) location.getYaw();
        packet.pitch = (float) location.getPitch();
        packet.mode = MovePlayerPacket.MODE_NORMAL;
        packet.onGround = location.getLevelBlock().getId() != 0;
        packet.ridingEid = 0;
        packet.frame = 0;

        return packet;
    }

    /**
     * Create the entity metadata for the hologram line.
     * @param localPlayer the player to create the entity metadata for.
     * @return the entity metadata for the hologram line.
     */
    protected @NonNull EntityMetadata createEntityMetadata(@NonNull LocalPlayer localPlayer, long entityId) {
        EntityMetadata entityMetadata = defaultDataProperties();
        entityMetadata.putString(Entity.DATA_NAMETAG, this.getTextFor(localPlayer, entityId));

        return entityMetadata;
    }

    public static @NonNull StaticTextLineImpl staticLine(@NonNull TextProvider textProvider, int height, double lineSpacing) {
        return new StaticTextLineImpl(
                Entity.entityCount++,
                height,
                lineSpacing,
                textProvider
        );
    }

    public static @NonNull UpdatableTextLineImpl updatableLine(@NonNull TextProvider textProvider, int height, double lineSpacing) {
        return new UpdatableTextLineImpl(
                Entity.entityCount++,
                height,
                lineSpacing,
                textProvider
        );
    }

    public static @NonNull HologramTextLine of(@NonNull TextProvider textProvider, int height, double lineSpacing, @NonNull String type) {
        return switch (type.toLowerCase()) {
            case "static" -> staticLine(
                    textProvider,
                    height,
                    lineSpacing
            );
            case "updatable" -> updatableLine(
                    textProvider,
                    height,
                    lineSpacing
            );
            default -> throw new IllegalArgumentException("Unknown type: " + type);
        };
    }

    public static @NonNull EntityMetadata defaultDataProperties() {
        EntityMetadata entityMetadata = new EntityMetadata();

        entityMetadata.put(new LongEntityData(Entity.DATA_FLAGS, (1L << Entity.DATA_FLAG_NO_AI)));
        entityMetadata.put(new LongEntityData(Entity.DATA_LEAD_HOLDER_EID, -1));
        entityMetadata.put(new FloatEntityData(Entity.DATA_SCALE, 0.01f));
        entityMetadata.put(new FloatEntityData(Entity.DATA_BOUNDING_BOX_HEIGHT, 0.01f));
        entityMetadata.put(new FloatEntityData(Entity.DATA_BOUNDING_BOX_WIDTH, 0.01f));
        entityMetadata.putBoolean(Entity.DATA_FLAG_CAN_SHOW_NAMETAG, true);
        entityMetadata.putBoolean(Entity.DATA_ALWAYS_SHOW_NAMETAG, true);

        return entityMetadata;
    }
}