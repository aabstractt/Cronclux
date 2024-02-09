package it.bitrule.cronclux.listener;

import cn.nukkit.Player;
import cn.nukkit.event.EventHandler;
import cn.nukkit.event.Listener;
import cn.nukkit.event.player.PlayerQuitEvent;
import it.bitrule.cronclux.Cronclux;
import lombok.NonNull;

public final class PlayerQuitListener implements Listener {

    @EventHandler
    public void onPlayerQuitEvent(@NonNull PlayerQuitEvent ev) {
        Player player = ev.getPlayer();

        Cronclux.getInstance()
                .getLocalPlayerObjectCache()
                .remove(player.getLoginChainData().getXUID());
    }
}