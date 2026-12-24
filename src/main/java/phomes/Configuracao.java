package phomes;

import net.kyori.adventure.text.Component;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.logging.Level;

public class Configuracao {

    private final JavaPlugin plugin;
    private FileConfiguration config;
    private FileConfiguration padrao;

    public Configuracao(JavaPlugin plugin) {
        this.plugin = plugin;
    }

    public void carregar() {
        FileConfiguration anterior = config;
        try {
            plugin.saveDefaultConfig();
            plugin.reloadConfig();
            FileConfiguration novo = plugin.getConfig();
            if (novo == null || novo.getConfigurationSection("mensagens") == null) {
                throw new IllegalStateException("config.yml invalido ou sem a secao 'mensagens'");
            }
            config = novo;
            config.options().copyDefaults(true);
            plugin.saveConfig();
        } catch (RuntimeException erro) {
            config = anterior != null ? anterior : plugin.getConfig();
            plugin.getLogger().log(Level.SEVERE,
                    "Falha ao carregar o config.yml. A configuracao anterior foi mantida.", erro);
        }
    }

    public void enviar(CommandSender destinatario, String chave, String... pares) {
        String mensagem = texto("mensagens." + chave, pares);
        if (mensagem.isEmpty()) {
            mensagem = "&cMensagem inexistente: " + chave;
        }
        enviarTexto(destinatario, mensagem);
    }

    public void enviarTexto(CommandSender destinatario, String mensagem) {
        Component componente = Texto.cor(texto("prefixo") + mensagem);
        try {
            destinatario.sendMessage(Texto.links(componente));
        } catch (RuntimeException | LinkageError erro) {
            if (plugin != null) {
                plugin.getLogger().log(Level.WARNING,
                        "Falha ao processar link na mensagem", erro);
            }
            destinatario.sendMessage(componente);
        }
    }

    private FileConfiguration padrao() {
        if (padrao != null) {
            return padrao;
        }
        InputStream fluxo = plugin != null
                ? plugin.getResource("config.yml")
                : Configuracao.class.getClassLoader().getResourceAsStream("config.yml");
        if (fluxo == null) {
            padrao = new YamlConfiguration();
            return padrao;
        }
        try (InputStreamReader leitor = new InputStreamReader(fluxo, StandardCharsets.UTF_8)) {
            padrao = YamlConfiguration.loadConfiguration(leitor);
        } catch (Exception erro) {
            padrao = new YamlConfiguration();
        }
        return padrao;
    }

    public String texto(String caminho, String... pares) {
        if (config == null) {
            return "";
        }
        String raw = config.getString(caminho, "");
        if (raw == null || raw.isEmpty()) {
            raw = padrao().getString(caminho, "");
        }

        String protegido = Texto.protegerUrls(Texto.unicode(raw));

        String traduzido = ChatColor.translateAlternateColorCodes('&', protegido);

        return Texto.substituir(Texto.restaurarUrls(traduzido), pares);
    }

    private String processarTagsHTML(String texto) {
        String resultado = texto;

        resultado = resultado.replace("</b>", "&r");
        resultado = resultado.replace("</i>", "&r");
        resultado = resultado.replace("</gradient>", "&r");

        resultado = resultado.replace("<b>", "&l");
        resultado = resultado.replace("<i>", "&o");

        java.util.regex.Pattern p = java.util.regex.Pattern.compile("<gradient:#([0-9A-Fa-f]{6}):");
        java.util.regex.Matcher m = p.matcher(resultado);
        StringBuilder sb = new StringBuilder();
        int lastEnd = 0;
        while (m.find()) {

            sb.append(resultado.substring(lastEnd, m.start()));
            String corHex = m.group(1);

            lastEnd = m.end();
        }

        sb.append(resultado.substring(lastEnd));
        resultado = sb.toString();

        resultado = resultado.replace("<", "");
        resultado = resultado.replace(">", "");

        resultado = ChatColor.translateAlternateColorCodes('&', resultado);

        return resultado;
    }

    public List<String> lista(String caminho, String... pares) {
        List<String> linhas = config.getStringList(caminho);
        if (linhas.isEmpty()) {
            linhas = padrao().getStringList(caminho);
        }
        List<String> resultado = new ArrayList<>();
        for (String linha : linhas) {
            resultado.add(Texto.substituir(linha, pares));
        }
        return resultado;
    }

    public String fonte() {
        return config.getString("painel.fonte", "");
    }

    public Material material(String caminho) {
        Material material = Material.matchMaterial(config.getString(caminho, ""));
        return material == null ? Material.STONE : material;
    }

    public List<Material> materiais(String caminho) {
        List<Material> resultado = new ArrayList<>();
        for (String nome : config.getStringList(caminho)) {
            Material material = Material.matchMaterial(nome);
            if (material != null && !material.isAir()) {
                resultado.add(material);
            }
        }
        if (resultado.isEmpty()) {
            resultado.add(Material.RED_BED);
        }
        return resultado;
    }

    public List<Integer> slots() {
        return inteiros("painel.slots", List.of(-1, -1, 11, 12, 13, 14, 15, -1, -1));
    }

    public List<Integer> dyeSlots() {
        return inteiros("painel.dye-slots", List.of(-1, -1, 20, 21, 22, 23, 24, -1, -1));
    }

    private List<Integer> inteiros(String caminho, List<Integer> padrao) {
        List<Integer> resultado = new ArrayList<>();
        List<?> valores = config.getList(caminho, new ArrayList<>());
        for (Object valor : valores) {
            try {
                int numero = Integer.parseInt(String.valueOf(valor));
                if (numero >= 0 && numero < 54 && !resultado.contains(numero)) {
                    resultado.add(numero);
                }
            } catch (NumberFormatException erro) {
                continue;
            }
        }
        return resultado.isEmpty() ? new ArrayList<>(padrao) : resultado;
    }

    public int tamanhoPainel() {
        int tamanho = config.getInt("painel.tamanho", 54);
        tamanho = Math.max(9, Math.min(54, tamanho));
        if (tamanho % 9 != 0) {
            tamanho = ((tamanho + 8) / 9) * 9;
        }
        return tamanho;
    }

    public int limitePadrao() {
        return Math.max(1, config.getInt("limites.padrao", 3));
    }

    public int limiteMaximo() {
        return Math.max(1, config.getInt("limites.maximo", 30));
    }

    public Map<String, Integer> grupos() {
        Map<String, Integer> resultado = new LinkedHashMap<>();
        ConfigurationSection secao = config.getConfigurationSection("limites.grupos");
        if (secao != null) {
            for (String chave : secao.getKeys(false)) {
                resultado.put(chave, secao.getInt(chave));
            }
        }
        for (Map<?, ?> vip : config.getMapList("limites.vips")) {
            Object objetoNome = vip.get("grupo");
            if (objetoNome == null) {
                objetoNome = vip.get("nome");
            }
            if (objetoNome == null) {
                continue;
            }
            String nome = String.valueOf(objetoNome).trim();
            if (nome.isEmpty()) {
                continue;
            }
            Object objetoQuantidade = vip.get("quantidade");
            if (objetoQuantidade == null) {
                objetoQuantidade = vip.get("limite");
            }
            if (objetoQuantidade == null) {
                objetoQuantidade = vip.get("homes");
            }
            try {
                int quantidade = Integer.parseInt(String.valueOf(objetoQuantidade));
                resultado.put(nome, Math.max(1, quantidade));
            } catch (NumberFormatException erro) {
                continue;
            }
        }
        return resultado;
    }

    public String permissaoGrupo() {
        return config.getString("limites.permissao-grupo", "group.%grupo%");
    }

    public String permissaoQuantidade() {
        return config.getString("limites.permissao-quantidade", "phomes.limite.%quantidade%");
    }

    public List<String> comandosProtegidos() {
        List<String> resultado = new ArrayList<>();
        for (String comando : config.getStringList("comandos-protegidos")) {
            resultado.add(comando.toLowerCase(Locale.ROOT));
        }
        return resultado;
    }

    public boolean importarEssentials() {
        return config.getBoolean("importar-essentials", true);
    }

    public boolean sincronizarEssentials() {
        return config.getBoolean("sincronizar-essentials", true);
    }

    public boolean interceptarComandos() {
        return config.getBoolean("interceptar-comandos", true);
    }

    public boolean importarTodosAoIniciar() {
        return config.getBoolean("importar-todos-ao-iniciar", true);
    }

    public boolean importarAoEntrar() {
        return config.getBoolean("importar-ao-entrar", true);
    }

    public boolean sobrescreverEssentials() {
        return config.getBoolean("sobrescrever-ao-importar", false);
    }

    public boolean renomearCliqueDireito() {
        return config.getBoolean("painel.renomear-clique-direito", true);
    }

    public boolean excluirShiftClique() {
        return config.getBoolean("painel.excluir-shift-clique", true);
    }

    public List<String> contagemTeleporte() {
        return config.getStringList("teleporte.contagem");
    }

    public int cooldownTeleporte() {
        return Math.max(0, config.getInt("teleporte.cooldown-segundos", 3));
    }

    public boolean somTeleporte() {
        return config.getBoolean("teleporte.som", true);
    }

    public boolean somContagem() {
        return config.getBoolean("teleporte.som-contagem", true);
    }

    public boolean tituloTeleporte() {
        return config.getBoolean("teleporte.titulo", true);
    }

    public boolean botaoHabilitado(String caminho) {
        return config.getBoolean("painel." + caminho + ".habilitado", true);
    }

    public int slotBotao(String caminho) {
        return config.getInt("painel." + caminho + ".slot", 0);
    }

    public String textoBotao(String caminho) {
        return config.getString("painel." + caminho + ".nome", "");
    }

    public File pastaEssentials() {
        String valor = config.getString("pasta-essentials", "Essentials/userdata");
        File base = plugin.getDataFolder().getParentFile();
        File raiz = base == null ? plugin.getDataFolder() : base;
        File pasta = new File(valor);
        if (!pasta.isAbsolute()) {
            pasta = new File(raiz, valor);
        }
        if (pasta.isDirectory()) {
            return pasta;
        }
        File essentialsX = new File(raiz, "EssentialsX/userdata");
        return essentialsX.isDirectory() ? essentialsX : pasta;
    }
}

