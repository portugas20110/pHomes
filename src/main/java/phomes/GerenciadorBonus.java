package phomes;

import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.io.IOException;
import java.util.UUID;

public final class GerenciadorBonus {

    private final PHomes plugin;
    private final File arquivo;
    private YamlConfiguration yaml;

    public GerenciadorBonus(PHomes plugin) {
        this.plugin = plugin;
        this.arquivo = new File(plugin.getDataFolder(), "bonus.yml");
        carregar();
    }

    public void carregar() {
        try {
            if (!arquivo.exists()) {
                arquivo.getParentFile().mkdirs();
                arquivo.createNewFile();
            }
            yaml = YamlConfiguration.loadConfiguration(arquivo);
        } catch (IOException erro) {
            plugin.getLogger().warning("Nao foi possivel carregar bonus.yml: " + erro.getMessage());
            yaml = new YamlConfiguration();
        }
    }

    public int obter(UUID uuid) {
        if (yaml == null || uuid == null) {
            return 0;
        }
        return Math.max(0, yaml.getInt("bonus." + uuid, 0));
    }

    public void adicionar(UUID uuid, int quantidade) {
        definir(uuid, obter(uuid) + quantidade);
    }

    public void definir(UUID uuid, int quantidade) {
        int valor = Math.max(0, quantidade);
        if (uuid == null || yaml == null) {
            return;
        }
        if (valor == 0) {
            yaml.set("bonus." + uuid, null);
        } else {
            yaml.set("bonus." + uuid, valor);
        }
        salvar();
    }

    private void salvar() {
        try {
            yaml.save(arquivo);
        } catch (IOException erro) {
            plugin.getLogger().warning("Nao foi possivel salvar bonus.yml: " + erro.getMessage());
        }
    }
}

