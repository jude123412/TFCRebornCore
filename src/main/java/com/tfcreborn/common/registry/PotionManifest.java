package com.tfcreborn.common.registry;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.tfcreborn.TFCRebornCore;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.alchemy.PotionUtils;
import net.minecraftforge.fml.loading.FMLPaths;

public final class PotionManifest
{
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    private static final Path PATH = FMLPaths.CONFIGDIR.get().resolve("tfcreborn").resolve("potions.json");

    private PotionManifest()
    {
    }

    public static void generate()
    {
        JsonObject root = new JsonObject();
        JsonArray potions = new JsonArray();

        PotionBrewingRegistry.getPotions().entrySet().stream().sorted(Comparator.comparing(entry -> entry.getValue().id().toString())).forEach(entry -> {
            Potion potion = entry.getKey();
            ResourceLocation id = entry.getValue().id();

            if (id.equals(new ResourceLocation("minecraft", "empty")))
            {
                return;
            }

            JsonObject data = new JsonObject();

            data.addProperty("id", id.toString());
            data.addProperty("color", PotionUtils.getColor(potion));

            potions.add(data);
        });

        root.add("potions", potions);

        String json = GSON.toJson(root);

        try
        {
            Files.createDirectories(PATH.getParent());

            if (Files.exists(PATH))
            {
                String existing = Files.readString(PATH);

                if (existing.equals(json))
                {
                    return;
                }
            }

            Files.writeString(PATH, json, StandardCharsets.UTF_8);

            TFCRebornCore.LOGGER.info("Potion manifest updated: {} potions", potions.size());
        } catch (IOException exception)
        {
            TFCRebornCore.LOGGER.error("Failed to generate potion manifest", exception);
        }
    }
}
