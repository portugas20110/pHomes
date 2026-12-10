package phomes;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;

public class OuvinteJogador implements Listener {

    private final PHomes plugin;

    public OuvinteJogador(PHomes plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void aoEntrar(PlayerJoinEvent evento) {
        if (!plugin.getConfiguracao().importarAoEntrar() || !plugin.getConfiguracao().importarEssentials()) {
            return;
        }
        Player jogador = evento.getPlayer();
        Bukkit.getScheduler().runTaskLater(plugin, () -> {
            if (!jogador.isOnline()) {
                return;
            }
            int quantidade = plugin.getEssentials().importar(jogador.getUniqueId());
            if (quantidade > 0) {
                plugin.getConfiguracao().enviar(jogador, "importadas", "%quantidade%", String.valueOf(quantidade));
            }
        }, 20L);
    }
}

