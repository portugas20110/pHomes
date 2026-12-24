package phomes;

import net.kyori.adventure.text.Component;
import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.ArrayList;
import java.util.List;

public final class Itens {

    private Itens() {
    }

    public static ItemStack criar(Material material, String nome, List<String> lore) {
        if (material == null || material.isAir()) {
            return new ItemStack(Material.AIR);
        }
        ItemStack item = new ItemStack(material);
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            PHomes plugin = PHomes.getInstancia();
            String fonte = plugin == null ? "" : plugin.getConfiguracao().fonte();
            meta.displayName(Texto.fonte(Texto.semItalico(Texto.cor(nome)), fonte));
            List<Component> linhas = new ArrayList<>();
            if (lore != null) {
                for (String linha : lore) {
                    linhas.add(Texto.fonte(Texto.semItalico(Texto.cor(linha)), fonte));
                }
            }
            if (!linhas.isEmpty()) {
                meta.lore(linhas);
            }
            meta.addItemFlags(ItemFlag.HIDE_ATTRIBUTES, ItemFlag.HIDE_ENCHANTS, ItemFlag.HIDE_UNBREAKABLE);
            item.setItemMeta(meta);
        }
        return item;
    }

    public static ItemStack brilho(ItemStack item) {
        if (item == null || item.getType().isAir()) {
            return item;
        }
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.addEnchant(Enchantment.LURE, 1, true);
            meta.addItemFlags(ItemFlag.HIDE_ENCHANTS, ItemFlag.HIDE_ATTRIBUTES, ItemFlag.HIDE_UNBREAKABLE);
            item.setItemMeta(meta);
        }
        return item;
    }
}

