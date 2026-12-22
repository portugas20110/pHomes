package phomes;

import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.Sound;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

public class ComandoHomes implements CommandExecutor, TabCompleter {

    private final PHomes plugin;

    public ComandoHomes(PHomes plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        return executar(sender, command.getName().toLowerCase(Locale.ROOT),
                label.toLowerCase(Locale.ROOT), args);
    }

    public boolean executar(CommandSender sender, String comando, String[] args) {
        return executar(sender, comando, comando, args);
    }

    public boolean executar(CommandSender sender, String comando, String label, String[] args) {
        Configuracao config = plugin.getConfiguracao();
        boolean loja = comando.equals("homelimite") || comando.equals("homelimit")
                || label.equals("homelimite") || label.equals("homelimit");
        if (loja) {
            if (!sender.hasPermission("phomes.admin")) {
                config.enviar(sender, "sem-permissao");
                return true;
            }
            executarHomelimite(sender, args);
            return true;
        }

        boolean administrador = sender.hasPermission("phomes.admin");
        if (!(sender instanceof Player)) {
            if (administrador && args.length > 1 && args[0].equalsIgnoreCase("dar")
                    && (comando.equals("home") || comando.equals("casa"))) {
                String[] adaptados = new String[args.length];
                adaptados[0] = "adicionar";
                System.arraycopy(args, 1, adaptados, 1, args.length - 1);
                alterarBonus(sender, adaptados, false);
                return true;
            }
            if (administrador && args.length > 0) {
                String sub = args[0].toLowerCase(Locale.ROOT);
                switch (sub) {
                    case "recarregar":
                        plugin.recarregar();
                        config.enviar(sender, "recarregado");
                        return true;
                    case "adicionar":
                    case "remover":
                        alterarBonus(sender, args, sub.equals("remover"));
                        return true;
                    case "resetar":
                        resetar(sender, args);
                        return true;
                    default:
                        break;
                }
            }
            config.enviar(sender, "jogador");
            return true;
        }

        Player jogador = (Player) sender;
        if (!jogador.hasPermission("phomes.use") && !administrador) {
            config.enviar(jogador, "sem-permissao");
            return true;
        }
        switch (comando) {
            case "home":
            case "casa":
                ir(jogador, args);
                break;
            case "sethome":
            case "setcasa":
                criar(jogador, args);
                break;
            case "delhome":
            case "delcasa":
            case "deletehome":
                remover(jogador, args);
                break;
            case "homes":
            case "casalist":
            case "phomes":
            case "phomesadmin":
                homes(jogador, args, label.equals("phomes") || label.equals("phomesadmin")
                        || comando.equals("phomes") || comando.equals("phomesadmin"));
                break;
            default:
                ajuda(jogador);
                break;
        }
        return true;
    }

    private void homes(Player jogador, String[] args, boolean administrador) {
        if (args.length == 0) {
            new MenuHomes(plugin, jogador).abrir();
            return;
        }
        String sub = args[0].toLowerCase(Locale.ROOT);
        switch (sub) {
            case "ajuda":
                if (administrador) {
                    ajudaAdmin(jogador);
                } else {
                    ajuda(jogador);
                }
                return;
            case "recarregar":
            case "importar":
            case "abrir":
            case "admin":
            case "adicionar":
            case "remover":
            case "resetar":
                administrar(jogador, args);
                return;
            default:
                Integer pagina = indice(sub);
                if (pagina != null) {
                    abrir(jogador, args);
                } else {
                    ajuda(jogador);
                }
        }
    }

    private void ir(Player jogador, String[] args) {
        if (args.length == 0) {
            new MenuHomes(plugin, jogador).abrir();
            return;
        }
        if (args[0].equalsIgnoreCase("dar")) {
            if (!jogador.hasPermission("phomes.admin")) {
                plugin.getConfiguracao().enviar(jogador, "sem-permissao");
                return;
            }
            String[] adaptados = new String[args.length + 1];
            adaptados[0] = "adicionar";
            System.arraycopy(args, 1, adaptados, 1, args.length - 1);
            alterarBonus(jogador, adaptados, false);
            return;
        }
        String nome = String.join(" ", args);
        UUID uuid = jogador.getUniqueId();
        Home casa = plugin.getHomes().buscar(uuid, nome);
        if (casa == null) {
            Integer indice = indice(nome);
            if (indice != null) {
                casa = plugin.getHomes().buscar(uuid, indice);
            }
        }
        if (casa == null) {
            erro(jogador, "home-inexistente", "%nome%", nome);
            return;
        }
        Teleporte.para(plugin, jogador, casa);
    }

    private void abrir(Player jogador, String[] args) {
        int pagina = 0;
        if (args.length > 0) {
            Integer indice = indice(args[0]);
            if (indice != null) {
                pagina = indice;
            }
        }
        new MenuHomes(plugin, jogador, pagina, false).abrir();
    }

    private void criar(Player jogador, String[] args) {
        UUID uuid = jogador.getUniqueId();
        if (args.length == 0) {
            int limite = plugin.getLimites().obter(jogador);
            int indice = plugin.getHomes().proximoIndice(uuid, limite);
            if (indice < 0) {
                erro(jogador, "limite-atingido", "%limite%", String.valueOf(limite));
                return;
            }
            plugin.getNomes().pedir(jogador, indice, 0, false, null);
            return;
        }
        String nome = String.join(" ", args).replace("%", "").trim();
        if (nome.isEmpty() || nome.length() > 32) {
            erro(jogador, "nome-invalido");
            return;
        }
        if (plugin.getHomes().buscar(uuid, nome) != null) {
            erro(jogador, "nome-duplicado", "%nome%", nome);
            return;
        }
        int limite = plugin.getLimites().obter(jogador);
        int indice = plugin.getHomes().proximoIndice(uuid, limite);
        if (indice < 0) {
            erro(jogador, "limite-atingido", "%limite%", String.valueOf(limite));
            return;
        }
        Home casa = new Home(nome, indice, jogador.getLocation());
        plugin.getHomes().definir(uuid, casa);
        plugin.getEssentials().sincronizarDefinir(uuid, nome, casa.getLocal());
        plugin.getConfiguracao().enviar(jogador, "home-definida", "%nome%", nome,
                "%numero%", String.valueOf(indice + 1));
        Texto.som(jogador, Sound.ENTITY_PLAYER_LEVELUP, 0.5F, 1.4F);
        new MenuHomes(plugin, jogador).abrir();
    }

    private void remover(Player jogador, String[] args) {
        UUID uuid = jogador.getUniqueId();
        if (args.length == 0) {
            new MenuHomes(plugin, jogador, true).abrir();
            plugin.getConfiguracao().enviar(jogador, "modo-excluir");
            return;
        }
        String nome = String.join(" ", args);
        Home casa = plugin.getHomes().buscar(uuid, nome);
        if (casa == null) {
            Integer indice = indice(nome);
            if (indice != null) {
                casa = plugin.getHomes().buscar(uuid, indice);
            }
        }
        if (casa == null) {
            erro(jogador, "home-inexistente", "%nome%", nome);
            return;
        }
        plugin.getHomes().remover(uuid, casa.getNome());
        plugin.getEssentials().sincronizarRemover(uuid, casa.getNome());
        plugin.getConfiguracao().enviar(jogador, "home-deletada", "%nome%", casa.getNome());
        Texto.som(jogador, Sound.ENTITY_VILLAGER_NO, 0.6F, 1.0F);
    }

    private void administrar(Player jogador, String[] args) {
        if (!jogador.hasPermission("phomes.admin")) {
            plugin.getConfiguracao().enviar(jogador, "sem-permissao");
            return;
        }
        if (args.length == 0) {
            ajudaAdmin(jogador);
            return;
        }
        switch (args[0].toLowerCase(Locale.ROOT)) {
            case "recarregar":
                plugin.recarregar();
                plugin.getConfiguracao().enviar(jogador, "recarregado");
                break;
            case "importar":
                int quantidade = plugin.getEssentials().importar(jogador.getUniqueId());
                String chave = quantidade > 0 ? "importadas" : "nenhuma-importada";
                plugin.getConfiguracao().enviar(jogador, chave, "%quantidade%", String.valueOf(quantidade));
                break;
            case "abrir":
                new MenuHomes(plugin, jogador).abrir();
                break;
            case "admin":
                abrirPainelAdmin(jogador, args);
                break;
            case "resetar":
                resetar(jogador, args);
                break;
            case "adicionar":
            case "remover":
                alterarBonus(jogador, args, args[0].equalsIgnoreCase("remover"));
                break;
            default:
                ajudaAdmin(jogador);
                break;
        }
    }

    private void executarHomelimite(CommandSender administrador, String[] args) {
        String[] adaptados = new String[args.length + 1];
        adaptados[0] = "adicionar";
        System.arraycopy(args, 0, adaptados, 1, args.length);
        alterarBonus(administrador, adaptados, false);
    }

    private static final class Alvo {
        private final UUID uuid;
        private final String nome;
        private final Player online;

        private Alvo(UUID uuid, String nome, Player online) {
            this.uuid = uuid;
            this.nome = nome;
            this.online = online;
        }
    }

    private Alvo resolverAlvo(String entrada) {
        Player online = Bukkit.getPlayerExact(entrada);
        if (online == null) {
            Collection<? extends Player> jogadores = Bukkit.getOnlinePlayers();
            if (jogadores != null) {
                for (Player candidato : jogadores) {
                    if (candidato.getName().equalsIgnoreCase(entrada)) {
                        online = candidato;
                        break;
                    }
                }
            }
        }
        if (online != null) {
            return new Alvo(online.getUniqueId(), online.getName(), online);
        }
        try {
            UUID uuid = UUID.fromString(entrada);
            return new Alvo(uuid, uuid.toString(), null);
        } catch (IllegalArgumentException erro) {
            OfflinePlayer offline = Bukkit.getOfflinePlayer(entrada);
            String nome = offline.getName() == null ? entrada : offline.getName();
            return new Alvo(offline.getUniqueId(), nome, null);
        }
    }

    private void abrirPainelAdmin(Player administrador, String[] args) {
        if (args.length != 2) {
            ajudaAdmin(administrador);
            return;
        }
        Alvo alvo = resolverAlvo(args[1]);
        plugin.getHomes().recarregar();
        int limite = alvo.online != null
                ? plugin.getLimites().obter(alvo.online)
                : Math.max(plugin.getConfiguracao().limitePadrao(),
                        plugin.getConfiguracao().limiteMaximo());
        int quantidade = plugin.getHomes().quantidade(alvo.uuid);
        plugin.getConfiguracao().enviar(administrador, "admin-painel",
                "%jogador%", alvo.nome,
                "%quantidade%", String.valueOf(quantidade),
                "%limite%", String.valueOf(limite));
        new MenuAdminHomes(plugin, administrador, alvo.uuid, alvo.nome, limite, 0).abrir();
    }

    private void resetar(CommandSender administrador, String[] args) {
        Configuracao config = plugin.getConfiguracao();
        if (args.length != 2) {
            ajudaAdmin(administrador);
            return;
        }
        plugin.getHomes().recarregar();
        if (args[1].equalsIgnoreCase("todos") || args[1].equalsIgnoreCase("all")) {
            Set<UUID> uuids = plugin.getHomes().uuidsComCasas();
            for (UUID uuid : uuids) {
                for (Home casa : new ArrayList<>(plugin.getHomes().casas(uuid))) {
                    plugin.getEssentials().sincronizarRemover(uuid, casa.getNome());
                }
            }
            int[] resultado = plugin.getHomes().limparTodos();
            config.enviar(administrador, "homes-resetadas-todos",
                    "%jogadores%", String.valueOf(resultado[0]),
                    "%quantidade%", String.valueOf(resultado[1]));
            return;
        }
        Alvo alvo = resolverAlvo(args[1]);
        List<Home> casas = new ArrayList<>(plugin.getHomes().casas(alvo.uuid));
        for (Home casa : casas) {
            plugin.getEssentials().sincronizarRemover(alvo.uuid, casa.getNome());
        }
        int quantidade = plugin.getHomes().removerTodos(alvo.uuid);
        config.enviar(administrador, quantidade > 0 ? "homes-resetadas" : "homes-resetar-vazio",
                "%jogador%", alvo.nome,
                "%quantidade%", String.valueOf(quantidade));
    }

    private void alterarBonus(CommandSender administrador, String[] args, boolean remover) {
        Configuracao config = plugin.getConfiguracao();
        if (args.length < 2 || args.length > 3) {
            ajudaAdmin(administrador);
            return;
        }
        String nome = args.length == 3 ? args[1]
                : (administrador instanceof Player ? administrador.getName() : "");
        String textoQuantidade = args.length == 3 ? args[2] : args[1];
        int quantidade;
        try {
            quantidade = Integer.parseInt(textoQuantidade);
        } catch (NumberFormatException erro) {
            config.enviar(administrador, "quantidade-invalida");
            return;
        }
        if (quantidade <= 0) {
            config.enviar(administrador, "quantidade-invalida");
            return;
        }
        UUID uuid = null;
        try {
            uuid = UUID.fromString(nome);
        } catch (IllegalArgumentException ignorado) {

        }
        OfflinePlayer alvo = uuid == null ? Bukkit.getOfflinePlayer(nome) : Bukkit.getOfflinePlayer(uuid);
        String nomeAlvo = alvo.getName();
        if (nomeAlvo == null) {
            config.enviar(administrador, "jogador-inexistente");
            return;
        }
        plugin.getBonus().adicionar(alvo.getUniqueId(), remover ? -quantidade : quantidade);
        int bonus = plugin.getBonus().obter(alvo.getUniqueId());
        Player online = alvo.getPlayer();
        if (online != null && online.isOnline()) {
            config.enviar(administrador, remover ? "bonus-removido" : "bonus-adicionado",
                    "%jogador%", nomeAlvo,
                    "%quantidade%", String.valueOf(quantidade),
                    "%limite%", String.valueOf(plugin.getLimites().obter(online)),
                    "%bonus%", String.valueOf(bonus));
        } else {
            config.enviar(administrador, remover ? "bonus-removido-offline" : "bonus-adicionado-offline",
                    "%jogador%", nomeAlvo,
                    "%quantidade%", String.valueOf(quantidade),
                    "%bonus%", String.valueOf(bonus));
        }
    }

    private void ajuda(Player jogador) {
        Configuracao config = plugin.getConfiguracao();
        for (String linha : config.lista("mensagens.ajuda")) {
            jogador.sendMessage(Texto.links(Texto.cor(config.texto("prefixo") + linha)));
        }
    }

    private void ajudaAdmin(CommandSender jogador) {
        Configuracao config = plugin.getConfiguracao();
        for (String linha : config.lista("mensagens.ajuda-admin")) {
            jogador.sendMessage(Texto.links(Texto.cor(config.texto("prefixo") + linha)));
        }
    }

    private void erro(Player jogador, String chave, String... pares) {
        plugin.getConfiguracao().enviar(jogador, chave, pares);
        Texto.som(jogador, Sound.ENTITY_VILLAGER_NO, 0.6F, 1.0F);
    }

    private Integer indice(String texto) {
        try {
            int valor = Integer.parseInt(texto.trim());
            return valor >= 1 ? valor - 1 : null;
        } catch (NumberFormatException erro) {
            return null;
        }
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        List<String> sugestoes = new ArrayList<>();
        if (!(sender instanceof Player)) {
            return sugestoes;
        }
        Player jogador = (Player) sender;
        String nomeComando = command.getName().toLowerCase(Locale.ROOT);
        String label = alias.toLowerCase(Locale.ROOT);
        String filtro = args.length == 0 ? "" : args[args.length - 1].toLowerCase(Locale.ROOT);

        boolean loja = label.equals("homelimite") || label.equals("homelimit");
        if (loja) {
            if (!jogador.hasPermission("phomes.admin")) {
                return sugestoes;
            }
            if (args.length == 1) {
                adicionarNicks(sugestoes, filtro);
            } else if (args.length == 2) {
                adicionarNumeros(sugestoes, Math.max(30, plugin.getConfiguracao().limiteMaximo()), filtro);
            }
            return sugestoes;
        }

        boolean admin = jogador.hasPermission("phomes.admin");
        if ((nomeComando.equals("home") || nomeComando.equals("casa")) && admin
                && args.length > 0 && args[0].equalsIgnoreCase("dar")) {
            if (args.length == 2) {
                adicionarNicks(sugestoes, filtro);
            } else if (args.length == 3) {
                adicionarNumeros(sugestoes, Math.max(30, plugin.getConfiguracao().limiteMaximo()), filtro);
            }
            return sugestoes;
        }

        if (nomeComando.equals("home") || nomeComando.equals("casa")
                || nomeComando.equals("delhome") || nomeComando.equals("delcasa")
                || nomeComando.equals("deletehome")) {
            if ((nomeComando.equals("home") || nomeComando.equals("casa")) && admin
                    && args.length == 1 && "dar".startsWith(filtro)) {
                sugestoes.add("dar");
            }
            for (Home casa : plugin.getHomes().casas(jogador.getUniqueId())) {
                if (casa.getNome().toLowerCase(Locale.ROOT).startsWith(filtro)) {
                    sugestoes.add(casa.getNome());
                }
            }
            adicionarNumeros(sugestoes, plugin.getLimites().obter(jogador), filtro);
            return sugestoes;
        }

        if (nomeComando.equals("homes") || nomeComando.equals("casalist")
                || nomeComando.equals("phomes") || nomeComando.equals("phomesadmin")) {
            if (args.length == 1) {
                if (admin) {
                    for (String opcao : List.of("recarregar", "importar", "abrir", "admin",
                            "adicionar", "remover", "resetar", "ajuda")) {
                        if (opcao.startsWith(filtro)) {
                            sugestoes.add(opcao);
                        }
                    }
                }
                int paginas = Math.max(1, (plugin.getConfiguracao().limiteMaximo() + 9) / 10);
                adicionarNumeros(sugestoes, paginas, filtro);
                return sugestoes;
            }
            if (!admin) {
                return sugestoes;
            }
            String sub = args[0].toLowerCase(Locale.ROOT);
            switch (sub) {
                case "adicionar":
                case "remover":
                    if (args.length == 2) {
                        adicionarNicks(sugestoes, filtro);
                    } else if (args.length == 3) {
                        adicionarNumeros(sugestoes, Math.max(30, plugin.getConfiguracao().limiteMaximo()), filtro);
                    }
                    break;
                case "admin":
                    if (args.length == 2) {
                        adicionarNicks(sugestoes, filtro);
                    }
                    break;
                case "resetar":
                    if (args.length == 2) {
                        if ("todos".startsWith(filtro)) {
                            sugestoes.add("todos");
                        }
                        adicionarNicks(sugestoes, filtro);
                    }
                    break;
                default:
                    break;
            }
        }
        return sugestoes;
    }

    private void adicionarNicks(List<String> sugestoes, String filtro) {
        Collection<? extends Player> jogadores = plugin.getServer().getOnlinePlayers();
        if (jogadores == null) {
            return;
        }
        for (Player online : jogadores) {
            if (online.getName().toLowerCase(Locale.ROOT).startsWith(filtro)) {
                sugestoes.add(online.getName());
            }
        }
    }

    private void adicionarNumeros(List<String> sugestoes, int maximo, String filtro) {
        for (int numero = 1; numero <= maximo; numero++) {
            String texto = String.valueOf(numero);
            if (texto.startsWith(filtro) && !sugestoes.contains(texto)) {
                sugestoes.add(texto);
            }
        }
    }
}

