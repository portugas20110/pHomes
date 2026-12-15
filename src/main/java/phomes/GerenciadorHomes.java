package phomes;

import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.HashSet;
import java.util.UUID;

public class GerenciadorHomes {

    private final PHomes plugin;
    private final File arquivo;
    private final Map<UUID, List<Home>> casas = new HashMap<>();
    private FileConfiguration yaml;

    public GerenciadorHomes(PHomes plugin) {
        this.plugin = plugin;
        this.arquivo = new File(plugin.getDataFolder(), "homes.yml");
    }

    public void carregar() {
        casas.clear();
        if (!arquivo.exists()) {
            try {
                arquivo.getParentFile().mkdirs();
                arquivo.createNewFile();
            } catch (IOException erro) {
                return;
            }
        }
        yaml = YamlConfiguration.loadConfiguration(arquivo);
        ConfigurationSection jogadores = yaml.getConfigurationSection("jogadores");
        if (jogadores == null) {
            return;
        }
        for (String chave : jogadores.getKeys(false)) {
            UUID uuid;
            try {
                uuid = UUID.fromString(chave);
            } catch (IllegalArgumentException erro) {
                continue;
            }
            List<Home> lista = new ArrayList<>();
            for (Map<?, ?> mapa : jogadores.getMapList(chave + ".casas")) {
                Home casa = Home.deMapa(mapa);
                if (casa != null) {
                    lista.add(casa);
                }
            }
            lista.sort(Comparator.comparingInt(Home::getIndice));
            casas.put(uuid, lista);
        }
    }

    public void salvar() {
        if (yaml == null) {
            return;
        }
        Map<String, Object> jogadores = new LinkedHashMap<>();
        for (Map.Entry<UUID, List<Home>> entrada : casas.entrySet()) {
            Map<String, Object> jogador = new LinkedHashMap<>();
            List<Map<String, Object>> lista = new ArrayList<>();
            for (Home casa : entrada.getValue()) {
                lista.add(casa.paraMapa());
            }
            jogador.put("casas", lista);
            jogadores.put(entrada.getKey().toString(), jogador);
        }
        yaml.set("jogadores", jogadores);
        try {
            yaml.save(arquivo);
        } catch (IOException erro) {
            plugin.getLogger().warning("Nao foi possivel salvar homes.yml.");
        }
    }

    public List<Home> casas(UUID uuid) {
        return casas.computeIfAbsent(uuid, chave -> new ArrayList<>());
    }

    public Home buscar(UUID uuid, String nome) {
        if (nome == null) {
            return null;
        }
        for (Home casa : casas(uuid)) {
            if (casa.getNome().equalsIgnoreCase(nome)) {
                return casa;
            }
        }
        return null;
    }

    public Home buscar(UUID uuid, int indice) {
        for (Home casa : casas(uuid)) {
            if (casa.getIndice() == indice) {
                return casa;
            }
        }
        return null;
    }

    public void definir(UUID uuid, Home casa) {
        Home existente = buscar(uuid, casa.getNome());
        List<Home> lista = casas(uuid);
        if (existente != null) {
            existente.setIndice(casa.getIndice());
            existente.setLocal(casa.getLocal());
        } else {
            Home ocupada = buscar(uuid, casa.getIndice());
            if (ocupada != null) {
                lista.remove(ocupada);
            }
            lista.add(casa);
        }
        lista.sort(Comparator.comparingInt(Home::getIndice));
        salvar();
    }

    public void remover(UUID uuid, String nome) {
        Home casa = buscar(uuid, nome);
        if (casa == null) {
            return;
        }
        casas(uuid).remove(casa);
        salvar();
    }

    public int proximoIndice(UUID uuid, int limite) {
        List<Home> lista = casas(uuid);
        for (int i = 0; i < limite; i++) {
            boolean livre = true;
            for (Home casa : lista) {
                if (casa.getIndice() == i) {
                    livre = false;
                    break;
                }
            }
            if (livre) {
                return i;
            }
        }
        return -1;
    }

    public int quantidade(UUID uuid) {
        return casas(uuid).size();
    }

    public int quantidadeTotal() {
        int total = 0;
        for (List<Home> lista : casas.values()) {
            total += lista.size();
        }
        return total;
    }

    public int removerTodos(UUID uuid) {
        List<Home> lista = casas.remove(uuid);
        int quantidade = lista == null ? 0 : lista.size();
        salvar();
        return quantidade;
    }

    public Set<UUID> uuidsComCasas() {
        Set<UUID> uuids = new HashSet<>();
        for (Map.Entry<UUID, List<Home>> entrada : casas.entrySet()) {
            if (!entrada.getValue().isEmpty()) {
                uuids.add(entrada.getKey());
            }
        }
        return uuids;
    }

    public int[] limparTodos() {
        int jogadores = 0;
        int total = 0;
        for (Map.Entry<UUID, List<Home>> entrada : casas.entrySet()) {
            List<Home> lista = entrada.getValue();
            if (lista.isEmpty()) {
                continue;
            }
            jogadores++;
            total += lista.size();
        }

        casas.clear();
        salvar();
        return new int[]{jogadores, total};
    }

    public void recarregar() {
        carregar();
    }
}

