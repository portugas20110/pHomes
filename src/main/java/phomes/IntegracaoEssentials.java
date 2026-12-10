package phomes;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;

import java.io.File;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

public class IntegracaoEssentials {

    private final PHomes plugin;

    public IntegracaoEssentials(PHomes plugin) {
        this.plugin = plugin;
    }

    public int importar(UUID uuid) {
        if (!plugin.getConfiguracao().importarEssentials()) {
            return 0;
        }
        Player jogador = Bukkit.getPlayer(uuid);
        int limite = jogador == null ? plugin.getConfiguracao().limitePadrao() : plugin.getLimites().obter(jogador);
        List<Map<String, Object>> encontradas = lerApi(uuid);
        if (encontradas.isEmpty()) {
            encontradas = lerArquivo(uuid);
        }
        int adicionadas = 0;
        for (Map<String, Object> dados : encontradas) {
            String nome = String.valueOf(dados.get("nome"));
            Location local = localDeMapa(dados);
            if (local == null) {
                continue;
            }
            Home existente = plugin.getHomes().buscar(uuid, nome);
            if (existente != null && !plugin.getConfiguracao().sobrescreverEssentials()) {
                continue;
            }
            int indice;
            if (existente != null) {
                indice = existente.getIndice();
            } else {
                if (plugin.getHomes().quantidade(uuid) >= limite) {
                    break;
                }
                indice = plugin.getHomes().proximoIndice(uuid, limite);
            }
            if (indice < 0) {
                continue;
            }
            plugin.getHomes().definir(uuid, new Home(nome, indice, local));
            adicionadas++;
        }
        if (adicionadas > 0) {
            plugin.getHomes().salvar();
        }
        return adicionadas;
    }

    public int importarTodos() {
        if (!plugin.getConfiguracao().importarEssentials()) {
            return 0;
        }
        File[] arquivos = plugin.getConfiguracao().pastaEssentials().listFiles((pasta, nome) ->
                nome.toLowerCase(Locale.ROOT).endsWith(".yml"));
        if (arquivos == null) {
            return 0;
        }
        int total = 0;
        for (File arquivo : arquivos) {
            String nome = arquivo.getName().substring(0, arquivo.getName().length() - 4);
            try {
                total += importar(UUID.fromString(nome));
            } catch (IllegalArgumentException erro) {
                continue;
            }
        }
        return total;
    }

    public void sincronizarDefinir(UUID uuid, String nome, Location local) {
        if (!plugin.getConfiguracao().sincronizarEssentials()) {
            return;
        }
        try {
            Object user = usuario(uuid);
            if (user != null) {
                user.getClass().getMethod("setHome", String.class, Location.class).invoke(user, nome, local);
            }
        } catch (Exception erro) {
            return;
        }
    }

    public void sincronizarRemover(UUID uuid, String nome) {
        if (!plugin.getConfiguracao().sincronizarEssentials()) {
            return;
        }
        try {
            Object user = usuario(uuid);
            if (user != null) {
                user.getClass().getMethod("delHome", String.class).invoke(user, nome);
            }
        } catch (Exception erro) {
            return;
        }
    }

    private Object usuario(UUID uuid) throws Exception {
        Plugin essentials = Bukkit.getPluginManager().getPlugin("Essentials");
        if (essentials == null) {
            essentials = Bukkit.getPluginManager().getPlugin("EssentialsX");
        }
        if (essentials == null) {
            return null;
        }
        return essentials.getClass().getMethod("getUser", UUID.class).invoke(essentials, uuid);
    }

    private List<Map<String, Object>> lerApi(UUID uuid) {
        List<Map<String, Object>> resultado = new ArrayList<>();
        try {
            Object user = usuario(uuid);
            if (user == null) {
                return resultado;
            }
            Object nomes = user.getClass().getMethod("getHomes").invoke(user);
            if (!(nomes instanceof Iterable<?>)) {
                return resultado;
            }
            for (Object objeto : (Iterable<?>) nomes) {
                String nome = String.valueOf(objeto);
                Object local = user.getClass().getMethod("getHome", String.class).invoke(user, nome);
                if (local instanceof Location) {
                    resultado.add(mapaDe(nome, (Location) local));
                }
            }
        } catch (Exception erro) {
            return new ArrayList<>();
        }
        return resultado;
    }

    private List<Map<String, Object>> lerArquivo(UUID uuid) {
        List<Map<String, Object>> resultado = new ArrayList<>();
        File arquivo = new File(plugin.getConfiguracao().pastaEssentials(), uuid.toString() + ".yml");
        if (!arquivo.exists()) {
            return resultado;
        }
        YamlConfiguration yaml = YamlConfiguration.loadConfiguration(arquivo);
        ConfigurationSection secao = yaml.getConfigurationSection("homes");
        if (secao == null) {
            return resultado;
        }
        for (String nome : secao.getKeys(false)) {
            Location local;
            if (secao.isConfigurationSection(nome)) {
                local = localDeSecao(secao.getConfigurationSection(nome));
            } else if (secao.isString(nome)) {
                local = localDeTexto(secao.getString(nome));
            } else {
                local = null;
            }
            if (local != null) {
                resultado.add(mapaDe(nome, local));
            }
        }
        return resultado;
    }

    private Location localDeSecao(ConfigurationSection secao) {
        if (secao == null) {
            return null;
        }
        String mundo = secao.getString("world-name", secao.getString("world", secao.getString("mundo")));
        World mundoObjeto = mundo == null ? null : Bukkit.getWorld(mundo);
        if (mundoObjeto == null) {
            return null;
        }
        return new Location(mundoObjeto, secao.getDouble("x"), secao.getDouble("y"), secao.getDouble("z"),
                (float) secao.getDouble("yaw"), (float) secao.getDouble("pitch"));
    }

    private Location localDeTexto(String texto) {
        if (texto == null) {
            return null;
        }
        String[] partes = texto.split(",");
        if (partes.length < 4) {
            return null;
        }
        World mundo = Bukkit.getWorld(partes[0].trim());
        if (mundo == null) {
            return null;
        }
        try {
            double x = Double.parseDouble(partes[1].trim());
            double y = Double.parseDouble(partes[2].trim());
            double z = Double.parseDouble(partes[3].trim());
            float yaw = partes.length > 4 ? Float.parseFloat(partes[4].trim()) : 0F;
            float pitch = partes.length > 5 ? Float.parseFloat(partes[5].trim()) : 0F;
            return new Location(mundo, x, y, z, yaw, pitch);
        } catch (NumberFormatException erro) {
            return null;
        }
    }

    private Location localDeMapa(Map<String, Object> dados) {
        World mundo = Bukkit.getWorld(String.valueOf(dados.get("mundo")));
        if (mundo == null) {
            return null;
        }
        return new Location(mundo, numero(dados.get("x")), numero(dados.get("y")), numero(dados.get("z")),
                (float) numero(dados.get("yaw")), (float) numero(dados.get("pitch")));
    }

    private double numero(Object valor) {
        try {
            return Double.parseDouble(String.valueOf(valor));
        } catch (NumberFormatException erro) {
            return 0D;
        }
    }

    private Map<String, Object> mapaDe(String nome, Location local) {
        Map<String, Object> mapa = new HashMap<>();
        mapa.put("nome", nome.replace("%", "").trim());
        mapa.put("mundo", local.getWorld() == null ? "" : local.getWorld().getName());
        mapa.put("x", local.getX());
        mapa.put("y", local.getY());
        mapa.put("z", local.getZ());
        mapa.put("yaw", local.getYaw());
        mapa.put("pitch", local.getPitch());
        return mapa;
    }
}

