package phomes;

import org.bukkit.Bukkit;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Consumer;

public abstract class Menu implements InventoryHolder {

    protected final PHomes plugin;
    protected final Player jogador;
    protected Inventory inventario;
    private final Map<Integer, Consumer<InventoryClickEvent>> acoes = new HashMap<>();

    protected Menu(PHomes plugin, Player jogador) {
        this.plugin = plugin;
        this.jogador = jogador;
    }

    public abstract String titulo();

    public abstract int tamanho();

    public abstract void montar();

    public void abrir() {
        inventario = Bukkit.createInventory(this, tamanho(), Texto.cor(titulo()));
        montar();
        jogador.openInventory(inventario);
    }

    public void clicar(InventoryClickEvent evento) {
        evento.setCancelled(true);
        if (inventario == null || evento.getClickedInventory() == null
                || !evento.getClickedInventory().equals(inventario)) {
            return;
        }
        Consumer<InventoryClickEvent> acao = acoes.get(evento.getSlot());
        if (acao != null) {
            Texto.som(jogador, Sound.UI_BUTTON_CLICK, 0.45F, 1.35F);
            acao.accept(evento);
        }
    }

    protected void botao(int slot, ItemStack item, Consumer<InventoryClickEvent> acao) {
        if (inventario == null || slot < 0 || slot >= inventario.getSize() || vazio(item)) {
            return;
        }
        inventario.setItem(slot, item);
        acoes.put(slot, acao);
    }

    protected void item(int slot, ItemStack item) {
        if (inventario == null || slot < 0 || slot >= inventario.getSize() || vazio(item)) {
            return;
        }
        inventario.setItem(slot, item);
        acoes.remove(slot);
    }

    protected void preencher(ItemStack item) {
        if (inventario == null || vazio(item)) {
            return;
        }
        for (int i = 0; i < inventario.getSize(); i++) {
            if (inventario.getItem(i) == null) {
                inventario.setItem(i, item);
            }
        }
    }

    protected void borda(ItemStack item) {
        if (inventario == null || vazio(item)) {
            return;
        }
        int tamanho = inventario.getSize();
        for (int i = 0; i < 9 && i < tamanho; i++) {
            item(i, item);
        }
        for (int i = tamanho - 9; i < tamanho; i++) {
            item(i, item);
        }
        for (int i = 9; i < tamanho - 9; i += 9) {
            item(i, item);
            if (i + 8 < tamanho) {
                item(i + 8, item);
            }
        }
    }

    private boolean vazio(ItemStack item) {
        return item == null || item.getType().isAir();
    }

    public Player getJogador() {
        return jogador;
    }

    @Override
    public Inventory getInventory() {
        return inventario;
    }
}

