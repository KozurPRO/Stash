package ru.kozur.aspixstash.config;

import eu.decentsoftware.holograms.api.holograms.Hologram;
import lombok.Getter;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.inventory.ItemStack;
import org.bukkit.metadata.FixedMetadataValue;
import ru.kozur.aspixstash.AspixStash;
import ru.kozur.aspixstash.ems.Stash;
import ru.kozur.aspixstash.utils.ItemBuilder;
import ru.kozur.aspixstash.utils.StashUtils;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

import static org.bukkit.Bukkit.getServer;

public class Configurations {
    @Getter
    private static final Map<String, Stash> registeredStashes = new HashMap<>();
    @Getter
    private static final Map<String, ItemStack> registeredKeys = new HashMap<>();
    @Getter
    private static final ArrayList<String> stashes = new ArrayList<>();

    public Configurations() {

        this.initStashes();
    }

    public void addItem(String stashName, ItemStack itemStack) {
        ConfigurationSection config = AspixStash.getInst().getConfig();

        ConfigurationSection stashField = config.getConfigurationSection(String.format("stashes.%s", stashName));

        ConfigurationSection itemsSection = stashField.getConfigurationSection("items");

        if (itemsSection == null) {
            itemsSection = stashField.createSection("items");
        }

        itemsSection.set(itemStack.getType().toString(), itemStack);

        AspixStash.getInst().saveConfig();
    }

    public ArrayList<ItemStack> getItems(String stashName) {
        ConfigurationSection config = AspixStash.getInst().getConfig();
        ArrayList<ItemStack> items = new ArrayList<>();

        ConfigurationSection itemsSection = config.getConfigurationSection("stashes." + stashName + ".items");
        if (itemsSection == null) {
            return items;
        }

        for (String key : itemsSection.getKeys(false)) {
            String path = "stashes." + stashName + ".items." + key;

            ItemStack itemStack = config.getItemStack(path);
            if (itemStack != null && itemStack.getType() != Material.AIR) {
                items.add(itemStack);
            }
        }

        return items;
    }

    private void initStashes() {

        ConfigurationSection config = AspixStash.getInst().getConfig();

        ConfigurationSection stashesField = config.getConfigurationSection("stashes");
        stashes.addAll(stashesField.getKeys(false));


        for (String stashName : stashes) {
            ConfigurationSection stashField = config.getConfigurationSection(String.format("stashes.%s", stashName));

            Material blockType = Material.getMaterial(stashField.getString("block"));

            ConfigurationSection locationField = stashField.getConfigurationSection("location");

            Location location = new Location(
                    getServer().getWorld(locationField.getString("world")),
                    locationField.getInt("x"),
                    locationField.getInt("y"),
                    locationField.getInt("z")
            );

            Block block = location.getBlock();
            block.setType(blockType);
            block.setMetadata("stash", new FixedMetadataValue(AspixStash.getInst(), stashName));
            block.setMetadata("stash_opened", new FixedMetadataValue(AspixStash.getInst(), false));

            ArrayList<String> hologramDisplay = (ArrayList<String>) stashField.getStringList("hologramDisplay");

            Hologram hologram = StashUtils.getHologram(stashName);
            if (hologram != null) hologram.delete();

            double hologramY = stashField.getDouble("hologramY");

            AspixStash.getInst().getStashManager().createHologram(location.clone().add(0.5, hologramY, 0.5), hologramDisplay, stashName);

            registeredStashes.put(stashName, new Stash(block, stashName, hologramDisplay, hologramY));


            ConfigurationSection keyField = stashField.getConfigurationSection("key");

            String keyName = keyField.getString("name");

            ArrayList<String> lore = (ArrayList<String>) keyField.getStringList("lore");

            ItemStack item = new ItemStack(Material.getMaterial(keyField.getString("material")));

            Boolean isEnchanted = keyField.getBoolean("enchanted");

            System.out.println(isEnchanted);

            ItemStack key = new ItemBuilder(item)
                    .name(keyName != null ? keyName : item.getItemMeta().getDisplayName())
                    .lore(lore != null ? lore : new ArrayList<>())
                    .fakeEnchant(isEnchanted != null ? isEnchanted : false)
                    .persistentData("stash_key", stashName)
                    .build();

            registeredKeys.put(stashName, key);
        }
    }
}
