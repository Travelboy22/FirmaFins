package dev.travelboy.firmafins.item;

import java.util.ArrayList;
import java.util.List;

import net.neoforged.fml.ModList;

/**
 * A wood that gets its own flippers. TFC woods always; ArborFirmaCraft ({@code afc}) and Beneath ({@code beneath})
 * woods are registered always, so worlds keep their items, but only show in the creative tab and get recipes
 * (through {@code neoforge:mod_loaded} conditions) when that mod is installed.
 *
 * @param name     the wood name, also the item id prefix: {@code firmafins:<name>_flippers}
 * @param modId    the mod that adds the wood's lumber
 */
public record Wood(String name, String modId) {
    public static final List<Wood> ALL;

    static {
        List<Wood> w = new ArrayList<>();
        for (String n : new String[] {"acacia", "ash", "aspen", "birch", "blackwood", "chestnut", "douglas_fir", "hickory", "kapok",
            "mangrove", "maple", "oak", "palm", "pine", "rosewood", "sequoia", "spruce", "sycamore", "white_cedar", "willow"}) {
            w.add(new Wood(n, "tfc"));
        }
        for (String n : new String[] {"araucaria", "baobab", "beech", "cypress", "eucalyptus", "fig", "ginkgo", "hevea", "ipe",
            "ironwood", "mahoe", "mahogany", "teak", "tualang"}) {
            w.add(new Wood(n, "afc"));
        }
        for (String n : new String[] {"crimson", "warped"}) {
            w.add(new Wood(n, "beneath"));
        }
        ALL = List.copyOf(w);
    }

    /** The lumber item this wood's flippers are carved from, for example {@code tfc:wood/lumber/oak}. */
    public String lumber() {
        return modId + ":wood/lumber/" + name;
    }

    public boolean isPresent() {
        return ModList.get() == null || ModList.get().isLoaded(modId);
    }
}
