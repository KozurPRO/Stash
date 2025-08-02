package ru.kozur.aspixstash.core;

import org.bukkit.block.Block;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.inventory.ItemStack;
import ru.evelapi.pkg.StringAPI;
import ru.kozur.aspixstash.AspixStash;
import ru.kozur.aspixstash.utils.ItemUtils;
import ru.kozur.aspixstash.utils.StashUtils;

public class EventProcessor implements Listener {
    @EventHandler
    private void on(PlayerInteractEvent evt) {
        Block block = evt.getClickedBlock();
        Player player = evt.getPlayer();
        ItemStack itemInHand = player.getItemInHand();
        if (evt.getAction() != Action.RIGHT_CLICK_BLOCK || block == null || !ItemUtils.hasPersistentDataValue("stash_key", itemInHand.getItemMeta()))
            return;

        if (!block.hasMetadata("stash")) {
            evt.setCancelled(true);
            return;
        }

        if (block.hasMetadata("stash") && block.hasMetadata("stash_opened")) {
            String stashName = block.getMetadata("stash").get(0).asString();
            boolean opened = block.getMetadata("stash_opened").get(0).asBoolean();

            if (!opened) {
                itemInHand.setAmount(itemInHand.getAmount() - 1);

                AspixStash.getInst().getStashManager().openStash(stashName, block, player);
                evt.setCancelled(true);
            } else {
                FileConfiguration config = AspixStash.getInst().getConfig();

                player.sendMessage(StringAPI.asColor(config.getString("stash_openning_message")));
                evt.setCancelled(true);
            }
        }
    }

    @EventHandler
    private void on(PlayerJoinEvent evt) {
        Player player = evt.getPlayer();

        if (StashManager.getLeavedPlayers().containsKey(player.getName())) {
            if (player.isOnline()) {
                ItemStack item = StashManager.getLeavedPlayers().get(player.getName());

                if (StashUtils.isHasSlots(player)) {
                    player.getInventory().addItem(item);
                } else {
                    player.getLocation().getWorld().dropItemNaturally(player.getLocation().clone().add(0, -0.2, 0), item);
                }

                StashManager.getLeavedPlayers().remove(evt.getPlayer().getName());
            }
        }
    }
}
