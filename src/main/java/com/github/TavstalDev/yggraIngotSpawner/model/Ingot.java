package com.github.TavstalDev.yggraIngotSpawner.model;

import lombok.Getter;
import org.bukkit.Material;

@Getter
public class Ingot {

    private final Material material;
    private final int weight;
    private final double money;

    public Ingot(Material material, int weight, double money) {
        this.material = material;
        this.weight = weight;
        this.money = money;
    }
}
