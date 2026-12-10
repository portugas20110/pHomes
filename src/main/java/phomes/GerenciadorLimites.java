package phomes;

import org.bukkit.entity.Player;
import org.bukkit.permissions.Permissible;

import java.util.Locale;
import java.util.Map;
import java.util.UUID;

public class GerenciadorLimites {

    private final PHomes plugin;

    public GerenciadorLimites(PHomes plugin) {
        this.plugin = plugin;
    }

    public int obter(Player jogador) {
        return obter(jogador, jogador.getUniqueId());
    }

    public int obter(Permissible permissivel, UUID uuid) {
        Configuracao config = plugin.getConfiguracao();
        Map<String, Integer> grupos = config.grupos();
        int limite = config.limitePadrao();
        int maior = limite;
        for (Map.Entry<String, Integer> entrada : grupos.entrySet()) {
            String nome = entrada.getKey();
            String padrao = config.permissaoGrupo();
            boolean possui = permissivel.hasPermission(padrao.replace("%grupo%", nome))
                    || permissivel.hasPermission(padrao.replace("%grupo%", nome.toLowerCase(Locale.ROOT)))
                    || permissivel.hasPermission(padrao.replace("%grupo%", nome.toUpperCase(Locale.ROOT)));
            if (possui) {
                limite = Math.max(limite, entrada.getValue());
            }
            maior = Math.max(maior, entrada.getValue());
        }
        maior = Math.max(maior, config.limiteMaximo());
        for (int quantidade = maior; quantidade >= 1; quantidade--) {
            String permissao = config.permissaoQuantidade().replace("%quantidade%", String.valueOf(quantidade));
            if (permissivel.hasPermission(permissao)) {

                limite = Math.max(limite, quantidade);
                break;
            }
        }
        if (plugin.getBonus() != null) {
            limite += plugin.getBonus().obter(uuid);
        }
        return limite;
    }
}

