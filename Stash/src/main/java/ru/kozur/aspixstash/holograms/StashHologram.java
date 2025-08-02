package ru.kozur.aspixstash.holograms;

import eu.decentsoftware.holograms.api.DHAPI;
import eu.decentsoftware.holograms.api.holograms.Hologram;
import eu.decentsoftware.holograms.api.holograms.HologramLine;
import lombok.Getter;
import org.bukkit.Location;
import org.bukkit.inventory.ItemStack;
import ru.kozur.aspixstash.AspixStash;

import java.util.ArrayList;

public class StashHologram {
    private ArrayList<HologramLine> textLines, itemLines;

    @Getter
    private Hologram dbHologram;
    @Getter
    private String name;

    public StashHologram(Location location, String name) {
        this.name = name;
        if (name.isEmpty()) this.name = AspixStash.getInst().getHologramsCache().getName();

        this.dbHologram = DHAPI.createHologram(this.name, location);
        this.textLines = new ArrayList<>();
        this.itemLines = new ArrayList<>();

    }

    public void clearHologram() {
        AspixStash.getInst().getHologramsCache().onHologramDeleted(this);
        dbHologram.delete();
    }

    public void addTextLine(String text) {
        this.textLines.add(DHAPI.addHologramLine(dbHologram, text));
    }

    public void addItemLine(ItemStack itemStack) {
        this.itemLines.add(DHAPI.addHologramLine(dbHologram, itemStack));
    }

    public void setText(int line_index, String text){
        if(this.textLines.size() < line_index)
            this.addTextLine(text);
        else {
            this.textLines.get(line_index).setText(text);
        }
    }
}

