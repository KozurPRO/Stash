package ru.kozur.aspixstash.utils;

import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import ru.evelapi.pkg.StringAPI;

import java.util.ArrayList;
import java.util.List;

public class ItemBuilder {
    public ItemStack item;

    public ItemBuilder(ItemStack item) {
        this.item = item;
    }

    public ItemBuilder(Material material) {
        this.item = new ItemStack(material);
    }

    public ItemBuilder name(String name) {
        ItemMeta meta = item.getItemMeta();
        meta.setDisplayName(StringAPI.asColor(name));
        item.setItemMeta(meta);
        return this;
    }

    public ItemBuilder lore(String... lore) {
        ItemMeta meta = item.getItemMeta();
        List<String> coloredLore = new ArrayList<>();
        for (String line : lore) {
            coloredLore.add(StringAPI.asColor(line));
        }
        meta.setLore(coloredLore);
        item.setItemMeta(meta);
        return this;
    }

    public ItemBuilder fakeEnchant(boolean enchant) {
        if (!enchant) return this;

        ItemMeta meta = item.getItemMeta();
        meta.addEnchant(Enchantment.DURABILITY, 1, true);
        meta.addItemFlags(ItemFlag.HIDE_ENCHANTS);
        item.setItemMeta(meta);
        return this;
    }

    public ItemBuilder lore(ArrayList<String> lore) {
        if (lore == null) return this;

        ItemMeta meta = item.getItemMeta();
        List<String> coloredLore = new ArrayList<>();
        for (String line : lore) {
            coloredLore.add(StringAPI.asColor(line));
        }
        meta.setLore(coloredLore);
        item.setItemMeta(meta);
        return this;
    }

    public ItemBuilder insertLore(String... lore) {
        ItemMeta meta = item.getItemMeta();
        List<String> coloredLore = new ArrayList<>();
        if (meta.getLore() != null) coloredLore.addAll(meta.getLore());


        for (String line : lore) {
            coloredLore.add(StringAPI.asColor(line));
        }

        meta.setLore(coloredLore);
        item.setItemMeta(meta);
        return this;
    }

    public ItemBuilder persistentData(String key, int value) {
        ItemMeta meta = item.getItemMeta();
        meta.getPersistentDataContainer().set(NamespacedKey.minecraft(key), PersistentDataType.INTEGER, value);
        item.setItemMeta(meta);
        return this;
    }

    public ItemBuilder persistentData(String key, boolean value) {
        ItemMeta meta = item.getItemMeta();
        meta.getPersistentDataContainer().set(NamespacedKey.minecraft(key), PersistentDataType.STRING, value ? "true" : "false");
        item.setItemMeta(meta);
        return this;
    }

    public ItemBuilder persistentData(String key, String value) {
        ItemMeta meta = item.getItemMeta();
        meta.getPersistentDataContainer().set(NamespacedKey.minecraft(key), PersistentDataType.STRING, value);
        item.setItemMeta(meta);
        return this;
    }

    public ItemBuilder amount(int amount) {
        item.setAmount(amount);
        return this;
    }

    public ItemStack build() {
        return item;
    }
}
