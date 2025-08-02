package ru.kozur.aspixstash.core;

import com.destroystokyo.paper.ParticleBuilder;
import eu.decentsoftware.holograms.api.holograms.Hologram;
import lombok.Getter;
import org.bukkit.*;
import org.bukkit.block.Block;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Item;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.metadata.FixedMetadataValue;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;
import ru.evelapi.pkg.StringAPI;
import ru.kozur.aspixstash.AspixStash;
import ru.kozur.aspixstash.config.Configurations;
import ru.kozur.aspixstash.ems.Stash;
import ru.kozur.aspixstash.holograms.StashHologram;
import ru.kozur.aspixstash.utils.StashUtils;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public class StashManager {
    @Getter
    private static final Map<String, ItemStack> leavedPlayers = new HashMap<>();

    public StashManager() {

    }

    public void createHologram(Location location, ArrayList<String> hologramDisplay, String name) {
        StashHologram hologram = new StashHologram(location, name);

        for (String text : hologramDisplay) {
            hologram.addTextLine(StringAPI.asColor(text));
        }
    }

    public void openStash(String stashName, Block block, Player player) {
        FileConfiguration config = AspixStash.getInst().getConfig();

        block.setMetadata("stash_opened", new FixedMetadataValue(AspixStash.getInst(), true));

        ArrayList<ItemStack> items = AspixStash.getInst().getConfigurations().getItems(stashName);

        ItemStack item = items.get((int) (Math.random() * items.size()));

        if (item != null) {
            spawnAnimation(block, item, player, stashName);
        }

        Hologram hologram = StashUtils.getHologram(stashName);
        hologram.delete();

        player.sendMessage(StringAPI.asColor(config.getString("stash_start_open_message")));
    }


    public void spawnAnimation(Block block, ItemStack item, Player player, String stashName) {
        new BukkitRunnable() {
            private int ticks = 0;
            private Item floatingItem = null;
            private StashHologram hologram = null;

            @Override
            public void run() {
                ticks++;
                if (ticks >= 60) {
                    floatingItem.remove();
                    hologram.clearHologram();
                    cancel();
                    Stash stash = Configurations.getRegisteredStashes().get(stashName);

                    createHologram(block.getLocation().clone().add(0.5, stash.getHologramY(), 0.5), stash.getHologramDisplay(), stashName);
                    block.setMetadata("stash_opened", new FixedMetadataValue(AspixStash.getInst(), false));

                    return;
                }

                if (ticks == 25) {
                    /*
                     * show win item
                     */
                    floatingItem = getFloatingItem(block, item);
                    hologram = new StashHologram(block.getLocation().clone().add(0.5, 1.8, 0.5), "");

                    String displayName = item.getItemMeta().getDisplayName();

                    if (!displayName.isEmpty()) {
                        hologram.addTextLine(item.getItemMeta().getDisplayName());
                    } else {
                        hologram.addTextLine(item.getI18NDisplayName());
                    }

                    Location soundLocation = block.getLocation().add(0.5, 1.0, 0.5);
                    block.getWorld().playSound(
                            soundLocation,
                            Sound.ENTITY_FIREWORK_ROCKET_BLAST,
                            5.0f,
                            1.0f
                    );

                    Location centerLoc = block.getLocation().clone().add(0.5, 1.25, 0.5);

                    new ParticleBuilder(Particle.CRIMSON_SPORE)
                            .location(centerLoc)
                            .extra(0.09f)
                            .count(40)
                            .allPlayers()
                            .spawn();

                    if (!player.isOnline()) {
                        leavedPlayers.put(player.getName(), item);
                        return;
                    }

                    if (StashUtils.isHasSlots(player)) {
                        player.getInventory().addItem(item);
                    } else {
                        player.getLocation().getWorld().dropItemNaturally(player.getLocation().clone().add(0, -0.2, 0), item);
                    }


                } else if (ticks < 25) {
                    Location centerLoc = block.getLocation().clone().add(0.5, 1.25, 0.5);

                    new ParticleBuilder(Particle.FLAME)
                            .location(centerLoc)
                            .extra(0.09f)
                            .count(2)
                            .allPlayers()
                            .spawn();

                    new ParticleBuilder(Particle.LAVA)
                            .location(centerLoc)
                            .count(1)
                            .extra(0.09f)
                            .allPlayers()
                            .spawn();


                    new ParticleBuilder(Particle.SMOKE_NORMAL)
                            .location(centerLoc)
                            .count(5)
                            .extra(0.09f)
                            .allPlayers()
                            .spawn();
                }
            }
        }.runTaskTimer(AspixStash.getInst(), 0L, 3L);
    }

    private Item getFloatingItem(Block block, ItemStack item) {
        Item floatingItem = (Item) block.getWorld().spawnEntity(block.getLocation().clone().add(0.5, 1, 0.5), EntityType.DROPPED_ITEM);
        floatingItem.setItemStack(item.clone());
        floatingItem.setVelocity(new Vector(0, 0, 0));
        floatingItem.setPickupDelay(Integer.MAX_VALUE);
        floatingItem.setGravity(false);
        floatingItem.setInvulnerable(true);

        return floatingItem;
    }
}

