package phomes;

import org.bukkit.Bukkit;
import org.bukkit.command.PluginCommand;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.List;

public class PHomes extends JavaPlugin {

    private static PHomes instancia;
    private Configuracao configuracao;
    private GerenciadorHomes homes;
    private GerenciadorLimites limites;
    private GerenciadorBonus bonus;
    private IntegracaoEssentials essentials;
    private GerenciadorNomes nomes;
    private ComandoHomes comando;

    @Override
    public void onEnable() {
        instancia = this;
        getDataFolder().mkdirs();
        configuracao = new Configuracao(this);
        configuracao.carregar();
        homes = new GerenciadorHomes(this);
        homes.carregar();
        bonus = new GerenciadorBonus(this);
        limites = new GerenciadorLimites(this);
        essentials = new IntegracaoEssentials(this);
        nomes = new GerenciadorNomes(this);
        comando = new ComandoHomes(this);
        Bukkit.getPluginManager().registerEvents(new OuvinteMenus(this), this);
        Bukkit.getPluginManager().registerEvents(new OuvinteComandos(this), this);
        Bukkit.getPluginManager().registerEvents(new OuvinteJogador(this), this);
        Bukkit.getPluginManager().registerEvents(new OuvinteTeleporte(this), this);
        Bukkit.getPluginManager().registerEvents(new OuvinteChat(this), this);
        for (String nome : List.of("home", "sethome", "delhome", "homes", "phomes", "homelimite")) {
            PluginCommand comandoPlugin = getCommand(nome);
            if (comandoPlugin != null) {
                comandoPlugin.setExecutor(comando);
                comandoPlugin.setTabCompleter(comando);
            }
        }
        if (configuracao.importarTodosAoIniciar()) {
            int quantidade = essentials.importarTodos();
            if (quantidade > 0) {
                getLogger().info(quantidade + " casas importadas do EssentialsX.");
            }
        }
        getLogger().info("pHomes ativo com " + homes.quantidadeTotal() + " casas.");
    }

    @Override
    public void onDisable() {
        if (homes != null) {
            homes.salvar();
        }
        instancia = null;
    }

    public void recarregar() {
        configuracao.carregar();
        homes.recarregar();
        if (bonus != null) {
            bonus.carregar();
        }
    }

    public static PHomes getInstancia() {
        return instancia;
    }

    public Configuracao getConfiguracao() {
        return configuracao;
    }

    public GerenciadorHomes getHomes() {
        return homes;
    }

    public GerenciadorLimites getLimites() {
        return limites;
    }

    public GerenciadorBonus getBonus() {
        return bonus;
    }

    public IntegracaoEssentials getEssentials() {
        return essentials;
    }

    public GerenciadorNomes getNomes() {
        return nomes;
    }

    public ComandoHomes getComando() {
        return comando;
    }
}

