package phomes;

import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.List;

public class MenuConfirmar extends Menu {

    private final String titulo;
    private final ItemStack alvo;
    private final Runnable confirmar;
    private final int pagina;
    private final boolean modoExclusao;
    private final Runnable voltar;

    public MenuConfirmar(PHomes plugin, Player jogador, String titulo, ItemStack alvo,
                         Runnable confirmar, int pagina, boolean modoExclusao) {
        this(plugin, jogador, titulo, alvo, confirmar, pagina, modoExclusao, null);
    }

    public MenuConfirmar(PHomes plugin, Player jogador, String titulo, ItemStack alvo,
                         Runnable confirmar, int pagina, boolean modoExclusao, Runnable voltar) {
        super(plugin, jogador);
        this.titulo = titulo;
        this.alvo = alvo;
        this.confirmar = confirmar;
        this.pagina = pagina;
        this.modoExclusao = modoExclusao;
        this.voltar = voltar;
    }

    @Override
    public String titulo() {
        return titulo;
    }

    @Override
    public int tamanho() {
        return 27;
    }

    @Override
    public void montar() {
        Configuracao config = plugin.getConfiguracao();
        preencher(Itens.criar(config.material("painel.fundo-material"),
                config.texto("painel.fundo-nome"), List.of()));
        borda(Itens.criar(config.material("painel.borda-material"),
                config.texto("painel.borda-nome"), List.of()));
        item(13, alvo);
        botao(11, Itens.criar(config.material("painel.confirmar.material-confirmar"),
                config.texto("painel.confirmar.nome-confirmar"),
                config.lista("painel.confirmar.lore-confirmar")), evento -> {
            jogador.closeInventory();
            Texto.som(jogador, Sound.ENTITY_PLAYER_LEVELUP, 0.5F, 1.3F);
            confirmar.run();
        });
        botao(15, Itens.criar(config.material("painel.confirmar.material-cancelar"),
                config.texto("painel.confirmar.nome-cancelar"),
                config.lista("painel.confirmar.lore-cancelar")), evento -> {
            Texto.som(jogador, Sound.UI_BUTTON_CLICK, 0.45F, 1.0F);
            if (voltar != null) {
                voltar.run();
            } else {
                new MenuHomes(plugin, jogador, pagina, modoExclusao).abrir();
            }
        });
    }
}

