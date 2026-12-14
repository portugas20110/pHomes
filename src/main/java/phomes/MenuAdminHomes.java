package phomes;

import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.List;
import java.util.UUID;
import java.util.function.Consumer;

public class MenuAdminHomes extends Menu {

    private static final int CASAS_POR_PAGINA = 10;

    private final UUID uuid;
    private final String nome;
    private final int limite;
    private final int pagina;

    public MenuAdminHomes(PHomes plugin, Player administrador, Player alvo, int pagina) {
        this(plugin, administrador, alvo.getUniqueId(), alvo.getName(),
                plugin.getLimites().obter(alvo), pagina);
    }

    public MenuAdminHomes(PHomes plugin, Player administrador, UUID uuid, String nome,
                          int limite, int pagina) {
        super(plugin, administrador);
        this.uuid = uuid;
        this.nome = nome;
        this.limite = limite;
        this.pagina = Math.max(0, pagina);
    }

    private int totalPaginas() {
        int total = Math.max(limite, plugin.getConfiguracao().limiteMaximo());
        return Math.max(1, (total + CASAS_POR_PAGINA - 1) / CASAS_POR_PAGINA);
    }

    private int paginaAtual() {
        return Math.min(pagina, totalPaginas() - 1);
    }

    @Override
    public String titulo() {
        Configuracao config = plugin.getConfiguracao();
        return config.texto("painel.admin-titulo",
                "%jogador%", nome,
                "%pagina%", String.valueOf(paginaAtual() + 1),
                "%total%", String.valueOf(totalPaginas()),
                "%quantidade%", String.valueOf(plugin.getHomes().quantidade(uuid)),
                "%limite%", String.valueOf(limite));
    }

    @Override
    public int tamanho() {
        return plugin.getConfiguracao().tamanhoPainel();
    }

    @Override
    public void montar() {
        Configuracao config = plugin.getConfiguracao();
        int atual = paginaAtual();
        int paginas = totalPaginas();
        int base = atual * CASAS_POR_PAGINA;

        preencher(Itens.criar(config.material("painel.fundo-material"),
                config.texto("painel.fundo-nome"), List.of()));
        borda(Itens.criar(config.material("painel.borda-material"),
                config.texto("painel.borda-nome"), List.of()));

        for (int posicao = 0; posicao < CASAS_POR_PAGINA; posicao++) {
            int indice = base + posicao;
            String[] pares = {"%numero%", String.valueOf(indice + 1)};

            Home casa = plugin.getHomes().buscar(uuid, indice);
            ItemStack cama;
            ItemStack corante;
            Consumer<org.bukkit.event.inventory.InventoryClickEvent> acaoCama;
            Consumer<org.bukkit.event.inventory.InventoryClickEvent> acaoCorante;

            if (casa != null) {
                String[] paresCasa = {"%nome%", casa.getNome(), "%numero%", String.valueOf(indice + 1)};
                cama = Itens.brilho(Itens.criar(config.material("painel.cama-material"),
                        config.texto("painel.cama-nome", paresCasa),
                        config.lista("painel.cama-lore", paresCasa)));
                corante = Itens.criar(config.material("painel.corante-deletar"),
                        config.texto("painel.corante-deletar-nome", pares),
                        config.lista("painel.corante-deletar-lore", pares));

                Runnable voltar = () -> new MenuAdminHomes(plugin, jogador, uuid, nome, limite, atual).abrir();
                Runnable remover = () -> {
                    plugin.getHomes().remover(uuid, casa.getNome());
                    plugin.getEssentials().sincronizarRemover(uuid, casa.getNome());
                    config.enviar(jogador, "admin-home-deletada",
                            "%nome%", casa.getNome(), "%jogador%", nome);
                    Texto.som(jogador, Sound.ENTITY_VILLAGER_NO, 0.6F, 1.0F);
                    voltar.run();
                };

                acaoCama = evento -> new MenuConfirmar(plugin, jogador,
                        config.texto("painel.confirmar.titulo-deletar", paresCasa), corante,
                        remover, atual, false, voltar).abrir();
                acaoCorante = acaoCama;
            } else {
                cama = Itens.criar(config.material("painel.cama-vazia"),
                        config.texto("painel.cama-vazia-nome", pares),
                        config.lista("painel.cama-vazia-lore", pares));
                corante = Itens.criar(config.material("painel.corante-vazio"),
                        config.texto("painel.corante-vazio-nome", pares),
                        config.lista("painel.corante-vazio-lore", pares));
                Runnable criar = () -> plugin.getNomes().pedirAdmin(jogador, uuid, nome, limite, indice, atual);
                acaoCama = evento -> criar.run();
                acaoCorante = evento -> criar.run();
            }

            int realSlot;
            int dyeRealSlot;
            if (posicao <= 4) {
                realSlot = 11 + posicao;
                dyeRealSlot = 20 + posicao;
            } else {
                realSlot = 29 + (posicao - 5);
                dyeRealSlot = 38 + (posicao - 5);
            }

            botao(realSlot, cama, acaoCama);
            if (dyeRealSlot != realSlot) {
                botao(dyeRealSlot, corante, acaoCorante);
            }
        }

        if (config.botaoHabilitado("botao-anterior") && atual > 0) {
            botao(config.slotBotao("botao-anterior"),
                    Itens.criar(config.material("painel.botao-anterior.material"),
                            config.textoBotao("botao-anterior"), List.of()),
                    evento -> new MenuAdminHomes(plugin, jogador, uuid, nome, limite, atual - 1).abrir());
        }
        if (config.botaoHabilitado("botao-proximo") && atual + 1 < paginas) {
            botao(config.slotBotao("botao-proximo"),
                    Itens.criar(config.material("painel.botao-proximo.material"),
                            config.textoBotao("botao-proximo"), List.of()),
                    evento -> new MenuAdminHomes(plugin, jogador, uuid, nome, limite, atual + 1).abrir());
        }
        if (config.botaoHabilitado("botao-fechar")) {
            botao(config.slotBotao("botao-fechar"),
                    Itens.criar(config.material("painel.botao-fechar.material"),
                            config.textoBotao("botao-fechar"), List.of()),
                    evento -> jogador.closeInventory());
        }
    }
}

