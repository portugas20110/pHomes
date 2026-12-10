package phomes;

import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.event.player.PlayerQuitEvent;

public class OuvinteTeleporte implements Listener {

    private final PHomes plugin;

    public OuvinteTeleporte(PHomes plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void aoMover(PlayerMoveEvent evento) {
        Teleporte.cancelarPorMovimento(evento, plugin);
    }

    @EventHandler
    public void aoSair(PlayerQuitEvent evento) {
        Teleporte.cancelar(evento.getPlayer().getUniqueId());
    }
}

