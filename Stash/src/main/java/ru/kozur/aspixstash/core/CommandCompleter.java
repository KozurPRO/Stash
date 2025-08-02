package ru.kozur.aspixstash.core;

import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import ru.kozur.aspixstash.config.Configurations;

import java.util.ArrayList;
import java.util.List;

public class CommandCompleter implements TabCompleter {
    @Override
    public @Nullable List<String> onTabComplete(@NotNull CommandSender sender, @NotNull Command command, @NotNull String alias, @NotNull String[] args) {
        List<String> completitions = new ArrayList<>();

        if (args.length == 1) {
            completitions.add("GIVE");
            completitions.add("ADD_ITEM");

            return completitions;
        }

        if (args.length == 2) {
            for (String key : Configurations.getStashes()) {
                completitions.add(key);
            }

            return completitions;
        }


        return null;
    }
}
