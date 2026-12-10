package phomes;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.AsyncPlayerChatEvent;

import java.util.UUID;

@SuppressWarnings("deprecation")
public class OuvinteChat implements Listener {

    private final PHomes plugin;

    public OuvinteChat(PHomes plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void aoChat(AsyncPlayerChatEvent evento) {
        Player jogador = evento.getPlayer();
        UUID uuid = jogador.getUniqueId();
        if (plugin.getNomes().obter(uuid) == null) {
            return;
        }
        evento.setCancelled(true);
        String mensagem = evento.getMessage().trim();
        if (mensagem.equalsIgnoreCase("cancelar")) {
            plugin.getNomes().cancelar(uuid);
            plugin.getConfiguracao().enviar(jogador, "nome-cancelado");
            return;
        }
        Bukkit.getScheduler().runTask(plugin, () -> plugin.getNomes().concluir(uuid, mensagem));
    }
}

