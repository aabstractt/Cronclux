package it.bitrule.cronclux.entities.impl.line.provider;

import cn.nukkit.Server;
import it.bitrule.cronclux.player.LocalPlayer;
import lombok.Data;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor @Data
public final class StaticTextProvider implements TextProvider {

    private final @NonNull String mainText;

    /**
     * Modify the text by the provider
     * @param localPlayer who see the text
     * @param entityId the entity id
     * @return text modified
     */
    @Override
    public @NonNull String provide(@NonNull LocalPlayer localPlayer, long entityId) {
        return this.mainText
                .replace("<player>", localPlayer.getName())
                .replace("<online_players>", String.valueOf(Server.getInstance().getOnlinePlayers().size()));
    }

    @Override
    public @NonNull String getOriginalName() {
        return "normal";
    }
}