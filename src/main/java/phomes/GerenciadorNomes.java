package phomes;

import org.bukkit.Bukkit;
import org.bukkit.Sound;
import org.bukkit.entity.Player;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class GerenciadorNomes {

    public static class Pedido {
        final int indice;
        final int pagina;
        final boolean modoExclusao;
        final Home casa;
        final UUID alvo;
        final String alvoNome;
        final int alvoLimite;
        final boolean admin;

        Pedido(int indice, int pagina, boolean modoExclusao, Home casa, UUID alvo,
               String alvoNome, int alvoLimite, boolean admin) {
            this.indice = indice;
            this.pagina = pagina;
            this.modoExclusao = modoExclusao;
            this.casa = casa;
            this.alvo = alvo;
            this.alvoNome = alvoNome;
            this.alvoLimite = alvoLimite;
            this.admin = admin;
        }
    }

    private final PHomes plugin;
    private final Map<UUID, Pedido> pedidos = new HashMap<>();

    public GerenciadorNomes(PHomes plugin) {
        this.plugin = plugin;
    }

    public void pedir(Player jogador, int indice, int pagina, boolean modoExclusao, Home casa) {
        pedir(jogador, indice, pagina, modoExclusao, casa, null, null, 0, false);
    }

    public void pedirAdmin(Player administrador, UUID alvo, String nome, int limite, int indice, int pagina) {
        pedir(administrador, indice, pagina, false, null, alvo, nome, limite, true);
    }

    private void pedir(Player jogador, int indice, int pagina, boolean modoExclusao, Home casa,
                       UUID alvo, String alvoNome, int alvoLimite, boolean admin) {
        UUID uuid = jogador.getUniqueId();
        pedidos.put(uuid, new Pedido(indice, pagina, modoExclusao, casa, alvo,
                alvoNome, alvoLimite, admin));
        jogador.closeInventory();
        Configuracao config = plugin.getConfiguracao();
        if (casa == null) {
            config.enviar(jogador, "nome-prompt-criar", "%numero%", String.valueOf(indice + 1));
        } else {
            config.enviar(jogador, "nome-prompt-renomear", "%nome%", casa.getNome());
        }
        config.enviar(jogador, "nome-cancelar");
        Texto.som(jogador, Sound.UI_BUTTON_CLICK, 0.45F, 1.35F);
    }

    public Pedido obter(UUID uuid) {
        return pedidos.get(uuid);
    }

    public void cancelar(UUID uuid) {
        pedidos.remove(uuid);
    }

    public void concluir(UUID uuid, String mensagem) {
        Pedido pedido = pedidos.remove(uuid);
        if (pedido == null) {
            return;
        }
        Player jogador = Bukkit.getPlayer(uuid);
        if (jogador == null || !jogador.isOnline()) {
            return;
        }
        Configuracao config = plugin.getConfiguracao();
        String nome = mensagem.replace("%", "").trim();
        if (nome.isEmpty() || nome.length() > 32) {
            erro(jogador, pedido, "nome-invalido");
            return;
        }
        if (pedido.admin) {
            criarAdmin(jogador, pedido, nome, config);
        } else if (pedido.casa == null) {
            criar(jogador, pedido, nome, config);
        } else {
            renomear(jogador, pedido, nome, config);
        }
    }

    private void criar(Player jogador, Pedido pedido, String nome, Configuracao config) {
        UUID uuid = jogador.getUniqueId();
        if (plugin.getHomes().buscar(uuid, nome) != null) {
            erro(jogador, pedido, "nome-duplicado", "%nome%", nome);
            return;
        }
        int limite = plugin.getLimites().obter(jogador);
        if (plugin.getHomes().quantidade(uuid) >= limite || plugin.getHomes().buscar(uuid, pedido.indice) != null) {
            erro(jogador, pedido, "limite-atingido", "%limite%", String.valueOf(limite));
            return;
        }
        Home casa = new Home(nome, pedido.indice, jogador.getLocation());
        plugin.getHomes().definir(uuid, casa);
        plugin.getEssentials().sincronizarDefinir(uuid, nome, casa.getLocal());
        config.enviar(jogador, "home-definida", "%nome%", nome, "%numero%", String.valueOf(pedido.indice + 1));
        sucesso(jogador, pedido);
    }

    private void criarAdmin(Player administrador, Pedido pedido, String nome, Configuracao config) {
        UUID uuid = pedido.alvo;
        if (uuid == null) {
            erro(administrador, pedido, "jogador-inexistente");
            return;
        }
        if (plugin.getHomes().buscar(uuid, nome) != null) {
            erro(administrador, pedido, "nome-duplicado", "%nome%", nome);
            return;
        }
        if (plugin.getHomes().buscar(uuid, pedido.indice) != null) {
            erro(administrador, pedido, "limite-atingido",
                    "%limite%", String.valueOf(pedido.alvoLimite));
            return;
        }
        Home casa = new Home(nome, pedido.indice, administrador.getLocation());
        plugin.getHomes().definir(uuid, casa);
        plugin.getEssentials().sincronizarDefinir(uuid, nome, casa.getLocal());
        config.enviar(administrador, "admin-home-definida",
                "%nome%", nome, "%jogador%", pedido.alvoNome);
        sucesso(administrador, pedido);
    }

    private void renomear(Player jogador, Pedido pedido, String nome, Configuracao config) {
        UUID uuid = jogador.getUniqueId();
        Home casa = plugin.getHomes().buscar(uuid, pedido.indice);
        if (casa == null) {
            erro(jogador, pedido, "home-inexistente", "%nome%", pedido.casa.getNome());
            return;
        }
        Home duplicada = plugin.getHomes().buscar(uuid, nome);
        if (duplicada != null && duplicada != casa) {
            erro(jogador, pedido, "nome-duplicado", "%nome%", nome);
            return;
        }
        String antigo = casa.getNome();
        casa.setNome(nome);
        plugin.getHomes().salvar();
        plugin.getEssentials().sincronizarRemover(uuid, antigo);
        plugin.getEssentials().sincronizarDefinir(uuid, nome, casa.getLocal());
        config.enviar(jogador, "home-renomeada", "%antigo%", antigo, "%nome%", nome);
        sucesso(jogador, pedido);
    }

    private void sucesso(Player jogador, Pedido pedido) {
        Texto.som(jogador, Sound.ENTITY_PLAYER_LEVELUP, 0.5F, 1.4F);
        if (pedido.admin && voltarAdmin(jogador, pedido)) {
            return;
        }
        new MenuHomes(plugin, jogador, pedido.pagina, pedido.modoExclusao).abrir();
    }

    private void erro(Player jogador, Pedido pedido, String chave, String... pares) {
        plugin.getConfiguracao().enviar(jogador, chave, pares);
        Texto.som(jogador, Sound.ENTITY_VILLAGER_NO, 0.6F, 1.0F);
        if (pedido.admin && voltarAdmin(jogador, pedido)) {
            return;
        }
        new MenuHomes(plugin, jogador, pedido.pagina, pedido.modoExclusao).abrir();
    }

    private boolean voltarAdmin(Player administrador, Pedido pedido) {
        if (pedido.alvo == null) {
            return false;
        }
        new MenuAdminHomes(plugin, administrador, pedido.alvo, pedido.alvoNome,
                pedido.alvoLimite, pedido.pagina).abrir();
        return true;
    }
}

