package ru.kozur.aspixstash.ems;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import org.bukkit.block.Block;

import java.util.ArrayList;

@AllArgsConstructor
@Getter
@Setter
public class Stash {
    private Block block;
    private String hologramName;
    private ArrayList<String> hologramDisplay;
    private double hologramY;
}
