package com.github.TavstalDev.yggraIngotSpawner.services.economy;

import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

/**
 * Defines economy operations used by the plugin.
 */
public interface IEconomyService {

    /**
     * Checks whether the backing economy provider is available.
     *
     * @return {@code true} if economy operations can be performed; {@code false} otherwise
     */
    boolean enabled();

    /**
     * Gets the current balance of a player.
     *
     * @param player the player to query
     * @return the player's balance, or {@code 0} if unavailable
     */
    double getBalance(@NotNull Player player);

    /**
     * Checks whether a player has at least the given amount.
     *
     * @param player the player to check
     * @param amount the required amount
     * @return {@code true} if the player has enough funds; {@code false} otherwise
     */
    boolean has(@NotNull Player player, double amount);

    /**
     * Withdraws the given amount from a player.
     *
     * @param player the player to withdraw from
     * @param amount the amount to withdraw
     * @return {@code true} if the withdrawal succeeded; {@code false} otherwise
     */
    boolean withdraw(@NotNull Player player, double amount);

    /**
     * Deposits the given amount to a player.
     *
     * @param player the player to deposit to
     * @param amount the amount to deposit
     * @return {@code true} if the deposit succeeded; {@code false} otherwise
     */
    boolean deposit(@NotNull Player player, double amount);

    /**
     * Gets the singular currency name from the economy provider.
     *
     * @return the singular currency name, or {@code null} if unavailable
     */
    String getCurrencySingular();

    /**
     * Gets the plural currency name from the economy provider.
     *
     * @return the plural currency name, or {@code null} if unavailable
     */
    String getCurrencyPlural();
}
