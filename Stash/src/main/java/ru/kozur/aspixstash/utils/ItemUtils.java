package ru.kozur.aspixstash.utils;

import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public class ItemUtils {
    public static boolean hasPersistentDataValue(String key, ItemMeta stackMeta) {
        if (stackMeta == null) return false;
        return stackMeta.getPersistentDataContainer().has(NamespacedKey.minecraft(key), PersistentDataType.STRING);
    }

    public static Map<String, Object> serializeItemStack(ItemStack item) {
        if (item == null) {
            return null;
        }

        Map<String, Object> itemData = new HashMap<>();

        itemData.put("material", item.getType().name());
        itemData.put("amount", item.getAmount());

        if (item.hasItemMeta()) {
            ItemMeta meta = item.getItemMeta();

            if (meta.hasDisplayName()) {
                itemData.put("display-name", meta.getDisplayName());
            }

            if (meta.hasLore()) {
                itemData.put("lore", meta.getLore());
            }

            if (meta.hasEnchants()) {
                Map<String, Integer> enchants = new HashMap<>();
                meta.getEnchants().forEach((enchant, level) ->
                        enchants.put(enchant.getKey().getKey(), level)
                );
                itemData.put("enchants", enchants);
            }

            if (!meta.getItemFlags().isEmpty()) {
                ArrayList<String> flags = new ArrayList<>();
                meta.getItemFlags().forEach(flag -> flags.add(flag.name()));
                itemData.put("item-flags", flags);
            }

            if (meta.isUnbreakable()) {
                itemData.put("unbreakable", true);
            }

            if (meta.hasCustomModelData()) {
                itemData.put("custom-model-data", meta.getCustomModelData());
            }

            if (meta instanceof org.bukkit.inventory.meta.PotionMeta) {
                org.bukkit.inventory.meta.PotionMeta potionMeta = (org.bukkit.inventory.meta.PotionMeta) meta;
                if (potionMeta.getBasePotionData().getType() != org.bukkit.potion.PotionType.UNCRAFTABLE) {
                    itemData.put("potion-type", potionMeta.getBasePotionData().getType().name());
                }
                if (potionMeta.hasCustomEffects()) {
                    ArrayList<Map<String, Object>> effects = new ArrayList<>();
                    for (org.bukkit.potion.PotionEffect effect : potionMeta.getCustomEffects()) {
                        Map<String, Object> effectData = new HashMap<>();
                        effectData.put("type", effect.getType().getName());
                        effectData.put("amplifier", effect.getAmplifier());
                        effectData.put("duration", effect.getDuration());
                        effectData.put("ambient", effect.isAmbient());
                        effectData.put("particles", effect.hasParticles());
                        effectData.put("icon", effect.hasIcon());
                        effects.add(effectData);
                    }
                    itemData.put("custom-effects", effects);
                }
            }

            if (meta instanceof org.bukkit.inventory.meta.BookMeta) {
                org.bukkit.inventory.meta.BookMeta bookMeta = (org.bukkit.inventory.meta.BookMeta) meta;
                if (bookMeta.hasTitle()) {
                    itemData.put("book-title", bookMeta.getTitle());
                }
                if (bookMeta.hasAuthor()) {
                    itemData.put("book-author", bookMeta.getAuthor());
                }
                if (bookMeta.hasPages()) {
                    itemData.put("book-pages", bookMeta.getPages());
                }
            }

            if (meta instanceof org.bukkit.inventory.meta.Damageable) {
                org.bukkit.inventory.meta.Damageable damageable = (org.bukkit.inventory.meta.Damageable) meta;
                if (damageable.hasDamage()) {
                    itemData.put("damage", damageable.getDamage());
                }
            }
        }

        return itemData;
    }

    /**
     * Десериализует ItemStack из Map данных
     * @param itemData Map с данными предмета
     * @return Восстановленный ItemStack
     */
    public static ItemStack deserializeItemStack(Map<String, Object> itemData) {
        if (itemData == null) {
            return null;
        }

        Material material = Material.getMaterial((String) itemData.get("material"));
        if (material == null) {
            return null;
        }

        int amount = (int) itemData.getOrDefault("amount", 1);
        ItemStack item = new ItemStack(material, amount);

        ItemMeta meta = item.getItemMeta();
        if (meta != null) {

            if (itemData.containsKey("display-name")) {
                meta.setDisplayName((String) itemData.get("display-name"));
            }

            if (itemData.containsKey("lore")) {
                meta.setLore((ArrayList<String>) itemData.get("lore"));
            }

            if (itemData.containsKey("enchants")) {
                Map<String, Integer> enchants = (Map<String, Integer>) itemData.get("enchants");
                enchants.forEach((enchantName, level) -> {
                    org.bukkit.enchantments.Enchantment enchant = org.bukkit.enchantments.Enchantment.getByKey(
                            NamespacedKey.minecraft(enchantName.toLowerCase())
                    );
                    if (enchant != null) {
                        meta.addEnchant(enchant, level, true);
                    }
                });
            }

            if (itemData.containsKey("item-flags")) {
                ArrayList<String> flags = (ArrayList<String>) itemData.get("item-flags");
                flags.forEach(flagName -> {
                    try {
                        org.bukkit.inventory.ItemFlag flag = org.bukkit.inventory.ItemFlag.valueOf(flagName);
                        meta.addItemFlags(flag);
                    } catch (IllegalArgumentException ignored) {}
                });
            }

            if (Boolean.TRUE.equals(itemData.get("unbreakable"))) {
                meta.setUnbreakable(true);
            }

            if (itemData.containsKey("custom-model-data")) {
                meta.setCustomModelData((Integer) itemData.get("custom-model-data"));
            }

            if (itemData.containsKey("damage") && meta instanceof org.bukkit.inventory.meta.Damageable) {
                ((org.bukkit.inventory.meta.Damageable) meta).setDamage((int) itemData.get("damage"));
            }

            item.setItemMeta(meta);
        }

        return item;
    }
}
