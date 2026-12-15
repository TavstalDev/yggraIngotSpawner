package com.github.TavstalDev.yggraIngotSpawner.gui;

import com.cryptomorin.xseries.XMaterial;
import com.github.TavstalDev.yggraIngotSpawner.IngotSpawner;
import com.github.TavstalDev.yggraLib.api.localization.ITranslationService;
import com.github.TavstalDev.yggraLib.api.utils.ListUtil;
import com.github.TavstalDev.yggraLib.api.utils.MapUtil;
import com.github.TavstalDev.yggraLib.bukkit.gui.GuiBase;
import com.github.TavstalDev.yggraLib.bukkit.gui.GuiButton;
import com.github.TavstalDev.yggraLib.bukkit.gui.IGuiService;
import com.github.TavstalDev.yggraLib.bukkit.items.IItemStackAccessor;
import com.github.TavstalDev.yggraLib.bukkit.utils.AdventureUtils;
import dev.triumphteam.gui.guis.BaseGui;
import dev.triumphteam.gui.guis.GuiItem;
import net.kyori.adventure.text.Component;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;

import java.util.*;

/**
 * Main GUI that lists configured ingot spawn locations and lets administrators
 * teleport to or remove them.
 */
public class MainGUI extends GuiBase {
    private final ITranslationService translator;
    private final IItemStackAccessor itemStackAccessor;
    private final IGuiService gui;
    /** GUI identifier used when registering/opening this menu. */
    public final static String ID = "main";
    private static final HashMap<UUID, Integer> playerPages = new HashMap<>();

    /**
     * Creates the main ingot locations GUI.
     *
     * @param plugin            the plugin instance
     * @param translator        translation service used for localized GUI text
     * @param itemStackAccessor item stack accessor used to modify GUI item meta
     * @param guiService        GUI service used to open/refresh/close menus
     */
    public MainGUI(IngotSpawner plugin, ITranslationService translator, IItemStackAccessor itemStackAccessor, IGuiService guiService) {
        super(ID, plugin, "main.yml",
                "gui.main.title",
                true,
                6,
                new LinkedHashMap<String, List<String>>() {{
                    put("item_slots", ListUtil.of("0-44"));
                }},
                new LinkedHashSet<GuiButton>() {{
                    // Placeholder
                    add(new GuiButton(null, "§r ", false, null, false,
                            ListUtil.of("46-47", "51-53"),
                            XMaterial.BLACK_STAINED_GLASS_PANE.parseItem()));
                    // Close button
                    add(new GuiButton("CLOSE","gui.common.close",
                            true, null, false, ListUtil.of("45"),
                            XMaterial.BARRIER.parseItem()));
                    // Previous button
                    add(new GuiButton("PREVIOUS_PAGE","gui.common.previous-page",
                            true, null, false, ListUtil.of("48"),
                            XMaterial.ARROW.parseItem()));
                    // Current Page button
                    add(new GuiButton("CURRENT_PAGE","gui.common.current-page",
                            true, null, false, ListUtil.of("49"),
                            XMaterial.PAPER.parseItem()));
                    // Next Page button
                    add(new GuiButton("NEXT_PAGE", "gui.common.next-page",
                            true, null, false, ListUtil.of("50"),
                            XMaterial.ARROW.parseItem()));
                }});

        this.translator = translator;
        this.itemStackAccessor = itemStackAccessor;
        this.gui = guiService;
    }

    /**
     * Refreshes the GUI contents for the given player.
     * <p>
     * Updates the current page indicator and renders configured ingot spawn locations in the
     * available item slots. Left-click teleports the player to a location; right-click removes it.
     * </p>
     *
     * @param player the player viewing the GUI
     * @param menu   the menu instance to update
     */
    @Override
    public void refresh(@NotNull Player player, @NotNull BaseGui menu) {
        UUID playerId = player.getUniqueId();

        // 1. Find page button
        int currentPage = playerPages.getOrDefault(playerId, 1);
        Component pageComp = AdventureUtils.parse(translator.localize(playerId,  "gui.common.current-page", MapUtil.of(
                "page", currentPage
        )));
        for (GuiButton btn : buttons) {
            if (Objects.equals(btn.getAction(), "CURRENT_PAGE")) {
                for (Integer slot : btn.getSlots()) {
                    GuiItem guiItem = menu.getGuiItem(slot);
                    if (guiItem == null)
                        continue;

                    ItemStack icon = guiItem.getItemStack();
                    itemStackAccessor.setDisplayName(icon, pageComp);
                }
            }
        }

        // Handle dynamic slots
        List<Integer> dynamicSlots = this.dynamicSlots.getOrDefault("item_slots", new ArrayList<>());
        List<Location> locations = IngotSpawner.instance.getLocationsData().locations;
        for (int i = 0; i < dynamicSlots.size(); i++) {
            int slot = dynamicSlots.get(i);
            int index = i + (currentPage - 1) * dynamicSlots.size();

            if (index >= locations.size()) {
                menu.removeItem(slot);
                continue;
            }

            Location location = locations.get(index);
            if (location == null) {
                logger.warn("Failed to get location.");
                continue;
            }

            ItemStack item = XMaterial.PAPER.parseItem();
            assert item != null;
            itemStackAccessor.setDisplayName(item, String.format("§fWorld: %s X: %s Y: %s Z: %s",
                    location.getWorld().getName(), location.getBlockX(), location.getBlockY(), location.getBlockZ()));
            List<String> lore = new ArrayList<>();
            lore.add("§r ");
            lore.add(translator.localize(playerId, "gui.main.left-click"));
            lore.add(translator.localize(playerId, "gui.main.right-click"));
            itemStackAccessor.setLore(item, lore);

            menu.setItem(slot, new GuiItem(item, event ->
            {
                if (event.isRightClick()) {
                    IngotSpawner.instance.getLocationsData().removeLocation(location);
                    refresh(player, menu);
                    return;
                }
                player.teleport(location);
            }));
        }
        menu.update();
    }

    /**
     * Handles GUI button actions.
     *
     * @param player the player who clicked
     * @param action the configured button action identifier
     * @param event  the inventory click event
     */
    @Override
    public void executeCommand(Player player, String action, InventoryClickEvent event) {
        UUID playerId = player.getUniqueId();
        switch (action.toUpperCase()) {
            case "NEXT_PAGE": {
                int arraySize = dynamicSlots.getOrDefault("item_slots", new ArrayList<>()).size();
                if (arraySize == 0) // prevent divide with zero
                    arraySize = 1;
                int maxPage = 1 + (IngotSpawner.instance.getLocationsData().locations.size() / arraySize);
                int page = playerPages.getOrDefault(playerId, 1) + 1;
                if (page > maxPage)
                    break;
                playerPages.put(playerId, page);

                BaseGui menu = gui.getMenu(player, ID);
                if (menu == null)
                    break;
                refresh(player, menu);
                break;
            }
            case "PREVIOUS_PAGE": {
                int page = playerPages.getOrDefault(playerId, 1) - 1;
                if (page <= 0)
                    break;
                playerPages.put(playerId, page);

                BaseGui menu = gui.getMenu(player, ID);
                if (menu == null)
                    break;
                refresh(player, menu);
                break;
            }
            case "CLOSE": {
                gui.close(player, false);
                break;
            }
        }
    }

    /**
     * Initializes GUI state when the menu is opened.
     *
     * @param player the player opening the GUI
     * @param args   optional open arguments (unused)
     */
    @Override
    public void onOpen(@NotNull Player player, Object... args) {
        BaseGui menu = gui.getMenu(player, ID);
        if (menu == null)
            return;

        playerPages.put(player.getUniqueId(), 1);
        refresh(player, menu);
    }

    /**
     * Cleans up per-player GUI state when the menu is closed.
     *
     * @param player the player closing the GUI
     */
    @Override
    public void onClose(@NotNull Player player) {
        playerPages.remove(player.getUniqueId());
    }
}