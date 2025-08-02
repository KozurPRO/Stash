package ru.kozur.aspixstash.core;

import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;
import ru.evelapi.pkg.StringAPI;
import ru.kozur.aspixstash.AspixStash;
import ru.kozur.aspixstash.config.Configurations;

public class CommandProcessor implements CommandExecutor {
    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {
        if (!sender.isOp()) return false;

        if (args.length < 2) {
            sender.sendMessage(StringAPI.asColor("&cУкажите имя Ключа"));
            return false;
        }


        String itemName = args[1];

        ItemStack itemStack = Configurations.getRegisteredKeys().get(itemName);

        if (itemStack == null) {
            sender.sendMessage(StringAPI.asColor("&cПредмет не найден"));
            return false;
        }

        itemStack = itemStack.clone();

        if (args.length > 2 && args[0].equalsIgnoreCase("give")) {
            String targetName = args[2];

            Player target = Bukkit.getPlayer(targetName);
            if (target != null) {

                int count = 1;
                if (args.length > 3) {
                    try {
                        count = Integer.parseInt(args[3]);
                    } catch (Exception ex) {}
                }

                itemStack.setAmount(count);

                target.getInventory().addItem(itemStack);

                sender.sendMessage(StringAPI.asColor("&8 | &fУспешная выдача &6x" + itemStack.getAmount() + " &f" + itemStack.getItemMeta().getDisplayName() + " &fдля игрока &6" + targetName));
            } else {
                sender.sendMessage(StringAPI.asColor("&cИгрок не найден"));
            }
        } else {
            Player player = ((Player) sender).getPlayer();

            if (args[0].equalsIgnoreCase("add_item")) {
                AspixStash.getInst().getConfigurations().addItem(args[1], player.getItemInHand());
                sender.sendMessage(StringAPI.asColor("&8 | &fУспешное добавление"));
                return false;
            }

            player.getInventory().addItem(itemStack);
            sender.sendMessage(StringAPI.asColor("&8 | &fУспешная выдача &6x" + itemStack.getAmount() + " &f" + itemStack.getItemMeta().getDisplayName()));
        }


        return false;
    }
}
