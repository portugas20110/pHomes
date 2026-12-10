package phomes;

import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;

public class OuvinteMenus implements Listener {

    private final PHomes plugin;

    public OuvinteMenus(PHomes plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void aoClicar(InventoryClickEvent evento) {
        if (evento.getInventory().getHolder() instanceof Menu menu) {
            menu.clicar(evento);
        }
    }

    @EventHandler
    public void aoArrastar(InventoryDragEvent evento) {
        if (evento.getInventory().getHolder() instanceof Menu) {
            evento.setCancelled(true);
        }
    }
}

