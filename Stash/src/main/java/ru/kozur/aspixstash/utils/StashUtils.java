package ru.kozur.aspixstash.utils;

import eu.decentsoftware.holograms.api.DHAPI;
import eu.decentsoftware.holograms.api.holograms.Hologram;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

public class StashUtils {
    public static Hologram getHologram(String name) {
        return DHAPI.getHologram(name);
    }

    public static boolean isHasSlots(Player player) {
        if (player.getInventory().firstEmpty() != -1) return true;

        for (int i = 0; i < player.getInventory().getSize(); i++) {
            ItemStack is = player.getInventory().getItem(i);
            if (is == null && i > 9 && i < 36)
                return true;
        }
        return false;
    }
}
