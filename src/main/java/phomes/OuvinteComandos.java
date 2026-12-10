package phomes;

import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerCommandPreprocessEvent;

import java.util.Arrays;
import java.util.List;
import java.util.Locale;

public class OuvinteComandos implements Listener {

    private final PHomes plugin;

    public OuvinteComandos(PHomes plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void aoComando(PlayerCommandPreprocessEvent evento) {
        Configuracao config = plugin.getConfiguracao();
        if (!config.interceptarComandos() || evento.isCancelled()) {
            return;
        }
        String mensagem = evento.getMessage().trim();
        if (!mensagem.startsWith("/")) {
            return;
        }
        String[] partes = mensagem.substring(1).split("\\s+");
        if (partes.length == 0) {
            return;
        }
        String comando = partes[0].toLowerCase(Locale.ROOT);
        List<String> protegidos = config.comandosProtegidos();
        if (!protegidos.contains(comando)) {
            return;
        }
        evento.setCancelled(true);
        plugin.getComando().executar(evento.getPlayer(), comando, Arrays.copyOfRange(partes, 1, partes.length));
    }
}

