package com.tfcreborn.common.registry;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

public final class PotionBrewingRegistry
{

    private static final Map<String, BrewingEntry> RECIPES = new LinkedHashMap<>();

    private PotionBrewingRegistry()
    {
    }

    public record BrewingEntry(String inputFluid, String outputFluid, String inputItem) {
    }

    public static void addRecipe(String potionId, String inputFluid, String outputFluid, String inputItem)
    {
        RECIPES.put(potionId, new BrewingEntry(inputFluid, outputFluid, inputItem));
    }

    public static Map<String, BrewingEntry> getRecipes()
    {
        return Collections.unmodifiableMap(RECIPES);
    }

    public static void clear()
    {
        RECIPES.clear();
    }
}
