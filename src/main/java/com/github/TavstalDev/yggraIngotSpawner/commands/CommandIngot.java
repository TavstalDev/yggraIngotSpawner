package com.github.TavstalDev.yggraIngotSpawner.commands;

import com.github.TavstalDev.yggraIngotSpawner.IngotSpawner;
import com.github.TavstalDev.yggraIngotSpawner.config.IngotLocationsData;
import com.github.TavstalDev.yggraIngotSpawner.gui.MainGUI;
import com.github.TavstalDev.yggraLib.api.utils.ListUtil;
import com.github.TavstalDev.yggraLib.api.utils.MapUtil;
import com.github.TavstalDev.yggraLib.bukkit.commands.CommandBase;
import com.github.TavstalDev.yggraLib.bukkit.commands.SubCommand;
import com.github.TavstalDev.yggraLib.bukkit.gui.IGuiService;
import com.github.TavstalDev.yggraLib.bukkit.services.IChatService;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.ConsoleCommandSender;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Handles the {@code /ingot} command and its subcommands.
 */
public class CommandIngot extends CommandBase {
    private final IngotSpawner plugin;
    private final IChatService chat;
    private final IGuiService guiService;

    /**
     * Creates and registers the ingot command.
     *
     * @param plugin the plugin instance
     * @throws IllegalAccessException if command registration fails in the base class
     */
    public CommandIngot(IngotSpawner plugin) throws IllegalAccessException {
        super(plugin, "ingot", "ingotspawner.commands.ingot", new ArrayList<SubCommand>() {
            {
                // HELP
                add(new SubCommand("help", "ingotspawner.commands.ingot", MapUtil.of(
                        "syntax", "",
                        "description", "commands.help.desc"
                )));
                // VERSION
                add(new SubCommand("version", "ingotspawner.commands.ingot", MapUtil.of(
                        "syntax", "",
                        "description", "commands.version.desc"
                )));
                // RELOAD
                add(new SubCommand("reload", "ingotspawner.commands.ingot.reload", MapUtil.of(
                        "syntax", "",
                        "description", "commands.reload.desc"
                )));
                // ADD LOCATION
                add(new SubCommand("add", "ingotspawner.commands.ingot.add", MapUtil.of(
                        "syntax", "",
                        "description", "commands.location.add.desc"
                )));
                // GUI
                add(new SubCommand("gui", "ingotspawner.commands.ingot.remove", MapUtil.of(
                        "syntax", "",
                        "description", "commands.location.gui.desc"
                )));
                // REMOVE LOCATION
                add(new SubCommand("remove", "ingotspawner.commands.ingot.remove", MapUtil.of(
                        "syntax", "",
                        "description", "commands.location.remove.desc"
                )));
            }
        });

        this.plugin = plugin;
        this.chat = plugin.getService(IChatService.class);
        this.guiService = plugin.getService(IGuiService.class);
    }

    /** {@inheritDoc} */
    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label,
                             String @NotNull [] args) {
        // Handle console sender
        if (sender instanceof ConsoleCommandSender) {
            chat.sendCommandReply(sender, "commands.error.console-caller");
            return true;
        }

        // Handle player sender
        Player player = (Player) sender;
        if (!player.hasPermission("ingotspawner.commands.ingot")) {
            chat.sendLocalizedMsg(player, "general.error.no-permission");
            return true;
        }

        if (args.length > 0) {
            switch (args[0].toLowerCase()) {
                case "help":
                case "?": {
                    // Parse the page number for the help command
                    int page = 1;
                    if (args.length > 1) {
                        try {
                            page = Integer.parseInt(args[1]);
                        } catch (Exception ex) {
                            chat.sendLocalizedMsg(player, "commands.error.invalid-page");
                            return true;
                        }
                    }

                    this.sendHelp(player, page);
                    return true;
                }
                case "version": {
                    Map<String, Object> parameters = new HashMap<>();

                    parameters.put("version", plugin.version());
                    chat.sendLocalizedMsg(player, "commands.version.current", parameters);

                    plugin.isUpToDate().thenAccept(upToDate -> {
                        if (upToDate == null || upToDate) {
                            chat.sendLocalizedMsg(player, "commands.version.up-to-date");
                        } else {
                            chat.sendLocalizedMsg(player, "commands.version.outdated",
                                    MapUtil.of("link", plugin.downloadUrl()));
                        }
                    }).exceptionally(e -> {
                        chat.sendLocalizedMsg(player, "commands.error.unknown-error");
                        return null;
                    });
                    return true;
                }
                case "reload": {
                    // Check if the player has permission to use the reload command
                    if (!player.hasPermission("ingotspawner.commands.ingot.reload")) {
                        chat.sendLocalizedMsg(player, "general.error.no-permission");
                        return true;
                    }

                    // Reload the plugin configuration
                    plugin.reload();
                    chat.sendLocalizedMsg(player, "commands.reload.done");
                    return true;
                }
                case "add": {
                    // Check if the player has permission to use the add command
                    if (!player.hasPermission("ingotspawner.commands.ingot.add")) {
                        chat.sendLocalizedMsg(player, "general.error.no-permission");
                        return true;
                    }

                    plugin.getLocationsData().addLocation(player.getLocation());
                    chat.sendLocalizedMsg(player, "commands.location.add.done");
                    return true;
                }
                case "gui": {
                    // Check if the player has permission to use the gui command
                    if (!player.hasPermission("ingotspawner.commands.ingot.remove")) {
                        chat.sendLocalizedMsg(player, "general.error.no-permission");
                        return true;
                    }

                    guiService.open(player, MainGUI.ID);
                    return true;
                }
                case "remove": {
                    // Check if the player has permission to use the remove command
                    if (!player.hasPermission("ingotspawner.commands.ingot.remove")) {
                        chat.sendLocalizedMsg(player, "general.error.no-permission");
                        return true;
                    }

                    IngotLocationsData locationsData = plugin.getLocationsData();
                    boolean removed = locationsData.removeLocation(player.getLocation());
                    if (removed) {
                        locationsData.set("locations", locationsData.locations);
                        locationsData.save();
                        chat.sendLocalizedMsg(player, "commands.location.remove.done");
                    } else {
                        chat.sendLocalizedMsg(player, "commands.location.remove.not-found");
                    }
                    return true;
                }
            }

            // Send an error message if the subcommand is invalid
            chat.sendLocalizedMsg(player, "commands.error.invalid-arguments");
            return true;
        }

        this.sendHelp(player, 1);
        return true;
    }

    /** {@inheritDoc} */
    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        switch (args.length){
            case 0:
            case 1: {
                return ListUtil.of("help", "version", "reload", "add", "gui", "remove");
            }
            default: {
                return ListUtil.of();
            }
        }
    }
}
