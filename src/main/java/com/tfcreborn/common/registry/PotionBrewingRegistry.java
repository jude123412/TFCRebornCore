package com.tfcreborn.common.registry;

import com.tfcreborn.mixin.common.minecraft.PotionBrewingAccessor;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.alchemy.PotionBrewing;
import net.minecraft.world.item.alchemy.PotionUtils;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraftforge.common.brewing.BrewingRecipe;
import net.minecraftforge.common.brewing.BrewingRecipeRegistry;
import net.minecraftforge.common.brewing.IBrewingRecipe;
import net.minecraftforge.registries.ForgeRegistries;

public final class PotionBrewingRegistry
{
    private PotionBrewingRegistry()
    {
    }

    public record EffectEntry(MobEffect effect, int duration, int amplifier) {
    }

    public record PotionEntry(Potion potion, ResourceLocation id, List<EffectEntry> effects) {
    }

    public record BrewingEntry(Potion inputPotion, Potion outputPotion, Ingredient inputItem) {
    }

    public static Map<Potion, PotionEntry> getPotions()
    {
        Map<Potion, PotionEntry> potions = new LinkedHashMap<>();

        for (Potion potion : ForgeRegistries.POTIONS.getValues())
        {
            ResourceLocation id = BuiltInRegistries.POTION.getKey(potion);

            List<EffectEntry> effects = new ArrayList<>();

            for (MobEffectInstance instance : potion.getEffects())
            {
                effects.add(new EffectEntry(instance.getEffect(), instance.getDuration(), instance.getAmplifier()));
            }

            potions.put(potion, new PotionEntry(potion, id, List.copyOf(effects)));
        }

        return Collections.unmodifiableMap(potions);
    }

    public static Map<Potion, List<BrewingEntry>> getBrewingRecipes()
    {
        Map<Potion, List<BrewingEntry>> recipes = new LinkedHashMap<>();

        // Vanilla brewing recipes
        for (PotionBrewing.Mix<Potion> mix : PotionBrewingAccessor.getPotionMixes())
        {
            addRecipe(recipes, mix.from.get(), mix.to.get(), mix.ingredient);
        }

        // Forge brewing recipes
        for (IBrewingRecipe recipe : BrewingRecipeRegistry.getRecipes())
        {
            if (recipe instanceof BrewingRecipe brewingRecipe)
            {
                Ingredient input = brewingRecipe.getInput();
                Ingredient ingredient = brewingRecipe.getIngredient();
                ItemStack output = brewingRecipe.getOutput();

                if (output.getItem() != Items.POTION)
                {
                    continue;
                }

                Potion outputPotion = PotionUtils.getPotion(output);

                for (ItemStack inputStack : input.getItems())
                {
                    if (inputStack.getItem() != Items.POTION)
                    {
                        continue;
                    }

                    Potion inputPotion = PotionUtils.getPotion(inputStack);

                    addRecipe(recipes, inputPotion, outputPotion, ingredient);
                }
            }
        }

        Map<Potion, List<BrewingEntry>> result = new LinkedHashMap<>();

        recipes.forEach((potion, entries) -> result.put(potion, List.copyOf(entries)));

        return Collections.unmodifiableMap(result);
    }

    public static int getPotionColor(Potion p)
    {
        return PotionUtils.getColor(p);
    }

    private static void addRecipe(Map<Potion, List<BrewingEntry>> recipes, Potion inputPotion, Potion outputPotion, Ingredient ingredient)
    {
        recipes.computeIfAbsent(outputPotion, key -> new ArrayList<>()).add(new BrewingEntry(inputPotion, outputPotion, ingredient));
    }
}
