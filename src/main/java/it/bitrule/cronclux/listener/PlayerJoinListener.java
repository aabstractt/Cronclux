package it.bitrule.cronclux.listener;

import cn.nukkit.Player;
import cn.nukkit.event.EventHandler;
import cn.nukkit.event.Listener;
import cn.nukkit.event.player.PlayerJoinEvent;
import it.bitrule.cronclux.Cronclux;
import it.bitrule.cronclux.player.LocalPlayer;
import lombok.NonNull;

public final class PlayerJoinListener implements Listener {

    @EventHandler
    public void onPlayerJoinEvent(@NonNull PlayerJoinEvent ev) {
        Player player = ev.getPlayer();
        if (!player.isOnline()) return;

        String xuid = player.getLoginChainData().getXUID();
        Cronclux.getInstance()
                .getLocalPlayerObjectCache()
                .add(xuid, new LocalPlayer(xuid, player.getName()));
    }
}