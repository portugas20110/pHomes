package phomes;

import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.ItemStack;

import java.util.List;
import java.util.UUID;
import java.util.function.Consumer;

public class MenuHomes extends Menu {

    private static final int CASAS_POR_PAGINA = 10;

    private final int pagina;
    private final boolean modoExclusao;
    private boolean avisoLimiteEnviado;

    public MenuHomes(PHomes plugin, Player jogador) {
        this(plugin, jogador, 0, false);
    }

    public MenuHomes(PHomes plugin, Player jogador, boolean modoExclusao) {
        this(plugin, jogador, 0, modoExclusao);
    }

    public MenuHomes(PHomes plugin, Player jogador, int pagina, boolean modoExclusao) {
        super(plugin, jogador);
        this.pagina = Math.max(0, pagina);
        this.modoExclusao = modoExclusao;
    }

    private int limite() {
        return plugin.getLimites().obter(jogador);
    }

    private int totalPaginas(int limite) {

        int total = Math.max(limite, plugin.getConfiguracao().limiteMaximo());
        return Math.max(1, (total + CASAS_POR_PAGINA - 1) / CASAS_POR_PAGINA);
    }

    private int paginaAtual(int limite) {
        return Math.min(pagina, totalPaginas(limite) - 1);
    }

    @Override
    public String titulo() {
        Configuracao config = plugin.getConfiguracao();
        int limite = limite();
        int paginas = totalPaginas(limite);
        int atual = paginaAtual(limite);
        String modo = config.texto(modoExclusao ? "painel.modo-excluir" : "painel.modo-normal");
        return config.texto("painel.titulo", "%modo%", modo, "%jogador%", jogador.getName(),
                "%pagina%", String.valueOf(atual + 1),
                "%total%", String.valueOf(paginas), "%limite%", String.valueOf(limite),
                "%quantidade%", String.valueOf(plugin.getHomes().quantidade(jogador.getUniqueId())));
    }

    @Override
    public int tamanho() {
        return plugin.getConfiguracao().tamanhoPainel();
    }

    @Override
    public void montar() {
        Configuracao config = plugin.getConfiguracao();
        UUID uuid = jogador.getUniqueId();
        int limite = limite();
        int paginas = totalPaginas(limite);
        int atual = paginaAtual(limite);
        int base = atual * CASAS_POR_PAGINA;
        preencher(Itens.criar(config.material("painel.fundo-material"),
                config.texto("painel.fundo-nome"), List.of()));
        borda(Itens.criar(config.material("painel.borda-material"),
                config.texto("painel.borda-nome"), List.of()));

        for (int posicao = 0; posicao < CASAS_POR_PAGINA; posicao++) {
            int indice = base + posicao;
            int realSlot;
            int dyeRealSlot;
            String[] pares = {"%numero%", String.valueOf(indice + 1)};
            String[] paresBloqueada = {"%numero%", String.valueOf(indice + 1), "%limite%", String.valueOf(limite)};

            ItemStack cama;
            ItemStack corante;
            Consumer<InventoryClickEvent> acaoCama;
            Consumer<InventoryClickEvent> acaoCorante;

            Home casa = plugin.getHomes().buscar(uuid, indice);
            boolean dentroLimite = indice < limite;

            if (casa != null && dentroLimite) {

                String[] paresCasa = {"%nome%", casa.getNome(), "%numero%", String.valueOf(indice + 1)};
                cama = Itens.brilho(Itens.criar(config.material("painel.cama-material"),
                        config.texto("painel.cama-nome", paresCasa),
                        config.lista("painel.cama-lore", paresCasa)));
                corante = Itens.criar(config.material("painel.corante-deletar"),
                        config.texto("painel.corante-deletar-nome", pares),
                        config.lista("painel.corante-deletar-lore", pares));
                acaoCama = evento -> {
                    if (modoExclusao || (config.excluirShiftClique() && evento.isShiftClick())) {
                        remover(casa);
                    } else if (config.renomearCliqueDireito() && evento.isRightClick()) {
                        plugin.getNomes().pedir(jogador, casa.getIndice(), atual, modoExclusao, casa);
                    } else {
                        Teleporte.para(plugin, jogador, casa);
                    }
                };
                acaoCorante = evento -> new MenuConfirmar(plugin, jogador,
                        config.texto("painel.confirmar.titulo-deletar", paresCasa), corante,
                        () -> remover(casa), atual, modoExclusao).abrir();
            } else if (dentroLimite) {

                cama = Itens.criar(config.material("painel.cama-vazia"),
                        config.texto("painel.cama-vazia-nome", pares),
                        config.lista("painel.cama-vazia-lore", pares));
                corante = Itens.criar(config.material("painel.corante-vazio"),
                        config.texto("painel.corante-vazio-nome", pares),
                        config.lista("painel.corante-vazio-lore", pares));
                int idx = indice;
                Runnable criar = () -> plugin.getNomes().pedir(jogador, idx, atual, modoExclusao, null);
                acaoCama = evento -> criar.run();
                acaoCorante = evento -> criar.run();
            } else {

                cama = Itens.criar(config.material("painel.cama-bloqueada"),
                        config.texto("painel.cama-bloqueada-nome", paresBloqueada),
                        config.lista("painel.cama-bloqueada-lore", paresBloqueada));
                corante = Itens.criar(config.material("painel.corante-bloqueado"),
                        config.texto("painel.corante-bloqueado-nome", paresBloqueada),
                        config.lista("painel.corante-bloqueado-lore", paresBloqueada));
                acaoCama = evento -> {
                    if (!avisoLimiteEnviado) {
                        avisoLimiteEnviado = true;
                        config.enviar(jogador, "mais-casas");
                    }
                };
                acaoCorante = acaoCama;
            }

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
                    evento -> new MenuHomes(plugin, jogador, atual - 1, modoExclusao).abrir());
        }
        if (config.botaoHabilitado("botao-proximo") && atual + 1 < paginas) {
            botao(config.slotBotao("botao-proximo"),
                    Itens.criar(config.material("painel.botao-proximo.material"),
                            config.textoBotao("botao-proximo"), List.of()),
                    evento -> new MenuHomes(plugin, jogador, atual + 1, modoExclusao).abrir());
        }
        if (config.botaoHabilitado("botao-fechar")) {
            botao(config.slotBotao("botao-fechar"),
                    Itens.criar(config.material("painel.botao-fechar.material"),
                            config.textoBotao("botao-fechar"), List.of()),
                    evento -> jogador.closeInventory());
        }
    }

    private void remover(Home casa) {
        UUID uuid = jogador.getUniqueId();
        plugin.getHomes().remover(uuid, casa.getNome());
        plugin.getEssentials().sincronizarRemover(uuid, casa.getNome());
        plugin.getConfiguracao().enviar(jogador, "home-deletada", "%nome%", casa.getNome());
        Texto.som(jogador, Sound.ENTITY_VILLAGER_NO, 0.6F, 1.0F);
        new MenuHomes(plugin, jogador, pagina, modoExclusao).abrir();
    }
}
