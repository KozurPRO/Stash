package ru.kozur.aspixstash.holograms;

import lombok.Getter;

import java.util.ArrayList;

public class HologramsCache {
    @Getter
    private final ArrayList<String> cachedNames;
    @Getter private final ArrayList<StashHologram> hologramsCache;
    private final String symbols;
    private final int nameMaxLength;
    public HologramsCache () {
        /**
         * Init
         */
        this.cachedNames = new ArrayList<>();
        this.hologramsCache = new ArrayList<>();
        this.symbols = "abcdefghijklmnopABCDEFGHIJKLMNOPxXzZwWyYcCrRsStTVv";
        this.nameMaxLength = Byte.MAX_VALUE >> 3;

    }
    public String getName () {
        String q_ = this.generateCescarName(this.nameMaxLength);

        while(this.cachedNames.contains(q_))
            q_ = this.generateCescarName(this.nameMaxLength);

        this.cachedNames.add(q_);
        return q_;
    }
    public void onHologramDeleted(StashHologram hologram) {
        this.cachedNames.remove(hologram.getName());
        this.hologramsCache.remove(hologram);
    }
    public String generateCescarName (int len) {
        String name = "";

        for(int i = 0; i < len; i++)
            name += symbols.charAt((int) Math.floor(Math.random() * symbols.length()));

        return name;
    }
}
