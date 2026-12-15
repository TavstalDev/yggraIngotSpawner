package com.github.TavstalDev.yggraIngotSpawner.config;

import com.cryptomorin.xseries.XMaterial;
import com.github.TavstalDev.yggraIngotSpawner.IngotSpawner;
import com.github.TavstalDev.yggraIngotSpawner.config.models.GeneralConfig;
import com.github.TavstalDev.yggraIngotSpawner.config.models.RedisConfig;
import com.github.TavstalDev.yggraIngotSpawner.model.Ingot;
import com.github.TavstalDev.yggraLib.api.utils.MapUtil;
import com.github.TavstalDev.yggraLib.bootstrap.YggraConfig;
import com.github.TavstalDev.yggraLib.shadow.bspfsystems.yamlconfiguration.configuration.ConfigurationSection;
import org.bukkit.Material;
import org.jetbrains.annotations.Nullable;

import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Random;
import java.util.Set;

/**
 * Main plugin configuration for ingot spawning.
 */
public class IngotSpawnerConfig extends YggraConfig {

    /**
     * Creates the plugin configuration backed by {@code config.yml}.
     *
     * @param plugin the plugin instance
     */
    public IngotSpawnerConfig(IngotSpawner plugin) {
        super(plugin, "config.yml", null);
    }

    /** General plugin settings. */
    public GeneralConfig general;
    /** Redis cache settings. */
    public RedisConfig redis;
    /** Spawn interval in seconds. */
    public long spawnInterval;
    /** Configured ingot definitions available for spawning. */
    public Set<Ingot> ingots;

    /**
     * {@inheritDoc}
     * <p>
     * Loads general settings and ingot definitions from the configuration, falling back to defaults
     * when no ingot data is present.
     * </p>
     */
    @Override
    protected void loadDefaults() {
        general = new GeneralConfig(this);
        redis = new RedisConfig(this);
        spawnInterval = resolveGet("ingots.spawn-interval", 300);
        resolveComments("ingots.spawn-interval",
                "Interval between ingot spawns, in seconds.");

        // Initialize ingots
        ingots = new LinkedHashSet<>();

        // Load ingot definitions from the configuration
        ConfigurationSection ingotConfigs = this.getConfigSection("ingots.data");
        if (ingotConfigs == null) {
            resolveGet("ingots.data", new LinkedHashMap<String, Object>(MapUtil.of(
                    "gold", MapUtil.of("material", "GOLD_INGOT", "weight", 70, "moneyReward", 25),
                    "diamond", MapUtil.of("material", "DIAMOND", "weight", 20, "moneyReward", 50),
                    "emerald", MapUtil.of("material", "EMERALD", "weight", 10, "moneyReward", 100)
            )));
            ingots.add(new Ingot(XMaterial.valueOf("GOLD_INGOT").get(), 70, 25));
            ingots.add(new Ingot(XMaterial.valueOf("DIAMOND").get(), 20, 50));
            ingots.add(new Ingot(XMaterial.valueOf("EMERALD").get(), 10, 100));
        }
        else {
            for (String entry : ingotConfigs.getKeys(false)) {
                ConfigurationSection ingotData = ingotConfigs.getConfigurationSection(entry);
                if (ingotData == null)
                    continue;
                String materialName = ingotData.getString("material", "GOLD_INGOT");
                Material material = XMaterial.valueOf(materialName).get();
                if (material == null) {
                    IngotSpawner.instance.logger().error("Invalid material name: " + materialName);
                    continue;
                }
                int weight = ingotData.getInt("weight", 10);
                double moneyReward = ingotData.getDouble("moneyReward", 25);
                ingots.add(new Ingot(material, weight, moneyReward));
            }
        }

        resolveComments("ingots.data",
                "Ingot definitions used for spawning.",
                "Each entry has a material, a spawn weight and a money reward.",
                "A money reward of 0 or less keeps the physical item.");
    }

    /**
     * Retrieves a custom ingot by its material type.
     *
     * @param material The `Material` to search for.
     * @return The corresponding `Ingot` object, or `null` if not found.
     */
    public @Nullable Ingot getIngotByMaterial(Material material) {
        for (Ingot ingot : ingots) {
            if (ingot.getMaterial() == material) {
                return ingot;
            }
        }
        return null;
    }

    /**
     * Selects a random ingot based on configured weights.
     * <p>
     * The weights of the ingots are used to determine the probability of selection.
     * </p>
     *
     * @return a randomly selected {@link Ingot}, or {@code null} if no ingot can be selected
     */
    public Ingot getRandomIngot() {
        int totalWeight = ingots.stream().mapToInt(Ingot::getWeight).sum();
        int randomWeight = new Random().nextInt(totalWeight);
        int currentWeight = 0;
        for (Ingot ingot : ingots) {
            currentWeight += ingot.getWeight();
            if (randomWeight < currentWeight) {
                return ingot;
            }
        }
        return null; // This should never happen
    }
}