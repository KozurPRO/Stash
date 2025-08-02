package ru.kozur.aspixstash;

import eu.decentsoftware.holograms.api.holograms.Hologram;
import lombok.Getter;
import org.bukkit.plugin.java.JavaPlugin;
import ru.kozur.aspixstash.config.Configurations;
import ru.kozur.aspixstash.core.CommandCompleter;
import ru.kozur.aspixstash.core.CommandProcessor;
import ru.kozur.aspixstash.core.EventProcessor;
import ru.kozur.aspixstash.core.StashManager;
import ru.kozur.aspixstash.ems.Stash;
import ru.kozur.aspixstash.holograms.HologramsCache;
import ru.kozur.aspixstash.utils.StashUtils;

public final class AspixStash extends JavaPlugin {
    @Getter
    private static AspixStash inst;
    @Getter
    public Configurations configurations;
    @Getter
    private HologramsCache hologramsCache;
    @Getter
    private StashManager stashManager;

    @Override
    public void onEnable() {
    saveDefaultConfig();

        inst = this;
        stashManager = new StashManager();
        configurations = new Configurations();
        hologramsCache = new HologramsCache();

        getServer().getPluginCommand("aspixstashes").setExecutor(new CommandProcessor());
        getServer().getPluginCommand("aspixstashes").setTabCompleter(new CommandCompleter());

        getServer().getPluginManager().registerEvents(new EventProcessor(), this);
    }

    @Override
    public void onDisable() {
        for (Stash stash : Configurations.getRegisteredStashes().values()) {
            Hologram hologram = StashUtils.getHologram(stash.getHologramName());
            if (hologram != null) hologram.delete();
        }
    }
}
