package com.github.TavstalDev.yggraIngotSpawner;

import com.github.TavstalDev.yggraIngotSpawner.commands.CommandIngot;
import com.github.TavstalDev.yggraIngotSpawner.config.IngotLocationsData;
import com.github.TavstalDev.yggraIngotSpawner.config.IngotSpawnerConfig;
import com.github.TavstalDev.yggraIngotSpawner.config.models.RedisConfig;
import com.github.TavstalDev.yggraIngotSpawner.events.PlayerEventListener;
import com.github.TavstalDev.yggraIngotSpawner.gui.MainGUI;
import com.github.TavstalDev.yggraIngotSpawner.services.economy.IEconomyService;
import com.github.TavstalDev.yggraIngotSpawner.services.economy.VaultEconomyService;
import com.github.TavstalDev.yggraIngotSpawner.services.nbt.NbtAccessor;
import com.github.TavstalDev.yggraIngotSpawner.task.SpawnTask;
import com.github.TavstalDev.yggraLib.api.cache.ICache;
import com.github.TavstalDev.yggraLib.api.cache.impl.MemoryCache;
import com.github.TavstalDev.yggraLib.api.cache.impl.RedisCache;
import com.github.TavstalDev.yggraLib.api.localization.ITranslationService;
import com.github.TavstalDev.yggraLib.api.scheduler.IScheduler;
import com.github.TavstalDev.yggraLib.api.scheduler.ITask;
import com.github.TavstalDev.yggraLib.bootstrap.YggraPlugin;
import com.github.TavstalDev.yggraLib.bukkit.gui.GuiService;
import com.github.TavstalDev.yggraLib.bukkit.gui.IGuiService;
import com.github.TavstalDev.yggraLib.bukkit.items.IItemStackAccessor;
import com.github.TavstalDev.yggraLib.bukkit.items.INbtAccessor;
import com.github.TavstalDev.yggraLib.bukkit.utils.VersionUtils;
import lombok.Getter;
import org.bukkit.Bukkit;
import org.bukkit.plugin.PluginManager;

/**
 * Main plugin entry point for yggraIngotSpawner.
 */
public final class IngotSpawner extends YggraPlugin<IngotSpawnerConfig> {

    /** Singleton plugin instance. */
    public static IngotSpawner instance;
    /** Shared Bukkit plugin manager reference. */
    public static final PluginManager pluginManager = Bukkit.getPluginManager();
    @Getter
    private IngotLocationsData locationsData;
    private ITask spawnTask;

    /** {@inheritDoc} */
    @Override
    public String downloadUrl() {
        return "https://api.github.com/repos/TavstalDev/yggraIngotSpawner/releases/latest";
    }

    /**
     * Creates the plugin instance with the configured resource identifier.
     */
    public IngotSpawner() {
        super(27763);
    }

    /** {@inheritDoc} */
    @Override
    public boolean onPrePluginEnable() {
        instance = this;
        _config = new IngotSpawnerConfig(this);
        _config.load();
        locationsData = new IngotLocationsData();
        locationsData.load();

        if (!pluginManager.isPluginEnabled("NBTAPI")) {
            _logger.error("NBTAPI is not installed, unloading...");
            pluginManager.disablePlugin(this);
            return false;
        }

        _serviceCollection.put(INbtAccessor.class, new NbtAccessor());
        return true;
    }

    /** {@inheritDoc} */
    @Override
    public void onPluginEnable() {
        _logger.info("Loading...");
        if (!VersionUtils.isAtLeast(1, 8)) {
            _logger.error("The plugin is not compatible with legacy versions of Minecraft. Please use a newer version of the game.");
            pluginManager.disablePlugin(this);
            return;
        }

        ITranslationService translator = getService(ITranslationService.class);
        if (translator == null) {
            _logger.error("Failed to load localizations... Unloading...");
            pluginManager.disablePlugin(this);
            return;
        }

        // Register economy integration
        _logger.debug("Setting up economy...");
        IEconomyService economyService = new VaultEconomyService(this);
        _serviceCollection.put(IEconomyService.class, economyService);
        if (!economyService.enabled())
            return;

        // Setup cache
        ICache cacheService;
        RedisConfig redis = config().redis;
        if (redis.isEnabled()) {
            cacheService = new RedisCache(
                    redis.getHost(),
                    redis.getPort(),
                    redis.getUsername(),
                    redis.getPassword()
            );
        } else {
            cacheService = new MemoryCache(logger().withModule(MemoryCache.class));
        }
        _serviceCollection.put(ICache.class, cacheService);

        // Setup GUI
        _logger.debug("Initializing gui...");
        IScheduler scheduler = getService(IScheduler.class);
        IItemStackAccessor itemStackAccessor = getService(IItemStackAccessor.class);
        IGuiService guiService = new GuiService(this, cacheService);
        _serviceCollection.put(IGuiService.class, guiService);
        guiService.register(new MainGUI(this, translator, itemStackAccessor, guiService));

        // Register event listeners.
        new PlayerEventListener(this);

        // Register commands
        _logger.debug("Registering commands...");
        try {
            new CommandIngot(this);
        }
        catch (Exception ex) {
            _logger.error("Failed to register commands.", ex);
        }

        // Register tasks
        if (scheduler == null) {
            _logger.error("Failed to get scheduler service.");
            pluginManager.disablePlugin(this);
            return;
        }
        if (spawnTask != null && !spawnTask.isCancelled())
            spawnTask.cancel();

        spawnTask = scheduler.runRepeating(new SpawnTask(), 0L, 20 * _config.spawnInterval);
        _logger.ok("Successfully loaded.");

        // Check for updates if enabled in configuration
        if (config().general.isCheckForUpdates()) {
            isUpToDate().thenAccept(upToDate -> {
                if (upToDate == null)
                    return;

                if (upToDate) {
                    _logger.ok("Plugin is up to date!");
                    return;
                }

                _logger.warn("A new version of the plugin is available at: " + downloadUrl());
            }).exceptionally(e -> {
                _logger.error("Failed to determine update status: " + e.toString());
                return null;
            });
        }
    }

    /**
     * {@inheritDoc}
     * <p>
     * Cancels the running spawn task if present.
     * </p>
     */
    @Override
    public void onPluginDisable() {
        if (spawnTask != null && !spawnTask.isCancelled())
            spawnTask.cancel();
        _logger.info("Successfully unloaded.");
    }

    /**
     * Reloads the plugin by restarting its lifecycle.
     * <p>
     * On Paper/Folia this performs an in-place reload cycle; on other platforms it disables and
     * re-enables the plugin through the plugin manager.
     * </p>
     */
    public void reload() {
        if (VersionUtils.isPaper() || VersionUtils.isFolia()) {
            onPrePluginDisable();
            onPluginDisable();
            if (onPrePluginEnable())
                onPluginEnable();
            return;
        }

        PluginManager pluginManager = Bukkit.getPluginManager();
        pluginManager.disablePlugin(this);
        pluginManager.enablePlugin(this);
    }
}
