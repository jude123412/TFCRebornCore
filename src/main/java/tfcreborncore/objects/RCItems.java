package tfcreborncore.objects;

import java.awt.*;

import net.dries007.tfc.ConfigTFC;
import net.dries007.tfc.api.registries.TFCRegistries;
import net.dries007.tfc.api.types.Metal;
import net.minecraft.client.renderer.block.model.ModelResourceLocation;
import net.minecraft.client.renderer.color.IItemColor;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.event.ColorHandlerEvent;
import net.minecraftforge.client.event.ModelRegistryEvent;
import net.minecraftforge.client.model.ModelLoader;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.fml.common.Loader;
import net.minecraftforge.oredict.OreDictionary;
import net.minecraftforge.registries.IForgeRegistry;

import com.google.common.collect.ImmutableList;

import tfcreborncore.Tags;
import tfcreborncore.objects.items.ItemRC;
import tfcreborncore.objects.items.ItemRCAnyMetal;
import tfcreborncore.objects.items.ItemRCHealingAxe;
import tfcreborncore.objects.items.ItemRCLumber;
import tfcreborncore.objects.items.ItemRCMetal;
import tfcreborncore.objects.items.ItemRCOre;
import tfcreborncore.objects.items.ItemRCTool;
import tfcreborncore.objects.items.ItemRCUniversalWeapon;
import tfcreborncore.objects.items.enums.ItemRCAnyMetalType;
import tfcreborncore.objects.items.enums.ItemRCLumberType;
import tfcreborncore.objects.items.enums.ItemRCMetalType;
import tfcreborncore.objects.items.enums.ItemRCOreType;
import tfcreborncore.objects.items.enums.ItemRCToolType;
import tfcreborncore.objects.items.enums.ItemRCType;
import tfcreborncore.recipe.enums.OreProcessingTypes;

public class RCItems {

    private static ImmutableList<Item> allOreItems;
    private static ImmutableList<Item> allMetalItems;
    private static ImmutableList<Item> allToolItems;
    private static ImmutableList<Item> allUniversalWeaponItems;
    private static ImmutableList<Item> allRegularItems;
    private static ImmutableList<Item> allWoodItems;
    private static ImmutableList<Item> allAnyMetalItems;

    private static ItemRCHealingAxe ItemHealingAxe;

    public static void registerItems(RegistryEvent.Register<Item> event) {
        registerOreItems(event);
        registerMetalItems(event);
        registerToolItems(event);
        registerAllUniversalWeaponItems(event);
        registerRegularItems(event);
        registerLumberWoodItems(event);
        registerAnyMetalItems(event);
        registerToolItem(event);
    }

    public static void registerItemColors(final ColorHandlerEvent.Item event) {
        registerOreItemColor(event);
        registerMetalItemColor(event);
        registerToolItemColor(event);
        registerUniversalWeaponItemColor(event);
        registerLumberItemColor(event);
        registerAnyMetalItemColor(event);
    }

    public static void registerItemModels(ModelRegistryEvent event) {
        registerModels(event);
    }

    private static void registerOreItems(RegistryEvent.Register<Item> event) {
        IForgeRegistry<Item> registry = event.getRegistry();

        ImmutableList.Builder<Item> oreItems = ImmutableList.builder();
        for (OreProcessingTypes processingType : OreProcessingTypes.values()) {
            if (processingType.getOre() != null) {
                if (processingType.getOre().isGraded()) {
                    for (ItemRCOreType type : ItemRCOreType.values()) {
                        String base = "ore/" + type.toString().toLowerCase() + "/" +
                                processingType.getOre().getRegistryName().getPath().toLowerCase();
                        Item oreType = register(registry, base,
                                ItemRCOreType.Create(processingType, type),
                                CreativeTabsRC.CT_ITEMS);

                        ItemRCOre ItemType = (ItemRCOre) oreType;
                        String path = ItemType.getOre().getRegistryName().getPath().toLowerCase();
                        OreDictionary.registerOre(toPascalCaseAlt(type.toString().toLowerCase()) + toPascalCase(path),
                                ItemType);
                        oreItems.add(oreType);
                    }
                }
            }
        }

        allOreItems = oreItems.build();
    }

    private static void registerMetalItems(RegistryEvent.Register<Item> event) {
        IForgeRegistry<Item> registry = event.getRegistry();

        ImmutableList.Builder<Item> metalItems = ImmutableList.builder();
        for (Metal metal : TFCRegistries.METALS) {

            for (ItemRCMetalType type : ItemRCMetalType.values()) {
                String name = metal.getRegistryName().getPath().toLowerCase();
                String base = "metal/" + type + "/" + name;

                boolean shouldRegister = (type.isToolHead() && metal.isToolMetal()) ||
                        (!type.isToolHead() && metal.isUsable());

                if (shouldRegister) {
                    Item metalType = register(registry, base,
                            ItemRCMetalType.Create(metal, type),
                            CreativeTabsRC.CT_ITEMS);

                    ItemRCMetal metalItemType = (ItemRCMetal) metalType;
                    String path = metalItemType.getMetal().getRegistryName().getPath().toLowerCase();

                    OreDictionary.registerOre(
                            toPascalCaseAlt(type.toString().toLowerCase()) + toPascalCase(path),
                            metalItemType);

                    if (metal.getRegistryName().getPath().contains("wrought_iron") &&
                            ConfigTFC.General.MISC.dictionaryIron) {
                        OreDictionary.registerOre(
                                toPascalCaseAlt(type.toString().toLowerCase()) + "Iron",
                                metalItemType);
                    }

                    metalItems.add(metalType);
                }
            }
        }

        allMetalItems = metalItems.build();
    }

    private static void registerToolItems(RegistryEvent.Register<Item> event) {
        IForgeRegistry<Item> registry = event.getRegistry();

        ImmutableList.Builder<Item> metalItems = ImmutableList.builder();
        for (Metal metal : TFCRegistries.METALS) {
            if (metal.isToolMetal()) {
                for (ItemRCToolType type : ItemRCToolType.values()) {
                    String name = metal.getRegistryName().getPath().toLowerCase();
                    String base = "metal/" + type + "/" + name;

                    Item metalType = register(registry, base,
                            ItemRCToolType.Create(metal, type),
                            CreativeTabsRC.CT_ITEMS);

                    ItemRCTool metalItemType = (ItemRCTool) metalType;
                    String path = metalItemType.getMetal().getRegistryName().getPath().toLowerCase();
                    OreDictionary.registerOre(toPascalCaseAlt(type.toString().toLowerCase()),
                            new ItemStack(metalItemType, 1, OreDictionary.WILDCARD_VALUE));
                    OreDictionary.registerOre(toPascalCaseAlt(type.toString().toLowerCase()) + toPascalCase(path),
                            metalItemType);
                    metalItems.add(metalType);
                }

            }
        }

        allToolItems = metalItems.build();
    }

    public static void registerAllUniversalWeaponItems(RegistryEvent.Register<Item> event) {
        IForgeRegistry<Item> registry = event.getRegistry();

        ImmutableList.Builder<Item> universalWeaponItems = ImmutableList.builder();
        for (Metal metal : TFCRegistries.METALS) {
            if (metal.isToolMetal()) {

                String base = "metal/universal_weapon/" + metal.getRegistryName().getPath().toLowerCase();
                Item universalWeapon = register(registry, base,
                        new ItemRCUniversalWeapon(metal),
                        CreativeTabsRC.CT_ITEMS);
                OreDictionary.registerOre("universalWeapon", universalWeapon);
                OreDictionary.registerOre("damageTypeSlashing", universalWeapon);
                OreDictionary.registerOre("damageTypeCrushing", universalWeapon);
                OreDictionary.registerOre("damageTypePiercing", universalWeapon);
                universalWeaponItems.add(universalWeapon);
            }
        }

        allUniversalWeaponItems = universalWeaponItems.build();
    }

    public static void registerRegularItems(RegistryEvent.Register<Item> event) {
        IForgeRegistry<Item> registry = event.getRegistry();

        ImmutableList.Builder<Item> regularItems = ImmutableList.builder();
        for (ItemRCType type : ItemRCType.values()) {
            String base = "regular/" + type.toString().toLowerCase();

            Item regularItemType = register(registry, base, ItemRCType.Create(type), CreativeTabsRC.CT_ITEMS);
            if (type.getDictionary() != null) OreDictionary.registerOre(type.getDictionary(), regularItemType);
            regularItems.add(regularItemType);
        }

        allRegularItems = regularItems.build();
    }

    public static void registerLumberWoodItems(RegistryEvent.Register<Item> event) {
        IForgeRegistry<Item> registry = event.getRegistry();

        ImmutableList.Builder<Item> forestryWoodItems = ImmutableList.builder();
        if (Loader.isModLoaded("forestry")) {
            for (ItemRCLumberType wood : ItemRCLumberType.values()) {
                String base = "wood/lumber/" + wood.toString().toLowerCase();

                Item regularItemType = register(registry, base, new ItemRCLumber(wood), CreativeTabsRC.CT_ITEMS);
                OreDictionary.registerOre("lumber", regularItemType);
                OreDictionary.registerOre("lumber" + toPascalCase(wood.toString().toLowerCase()), regularItemType);
                forestryWoodItems.add(regularItemType);
            }
        }

        allWoodItems = forestryWoodItems.build();
    }

    public static void registerAnyMetalItems(RegistryEvent.Register<Item> event) {
        IForgeRegistry<Item> registry = event.getRegistry();

        ImmutableList.Builder<Item> anyMetalItems = ImmutableList.builder();
        for (Metal metal : TFCRegistries.METALS) {
            String metalName = metal.getRegistryName().getPath().toLowerCase();

            for (ItemRCAnyMetalType type : ItemRCAnyMetalType.values()) {
                String name = "metal/" + type.toString().toLowerCase() + "/" + metalName;

                boolean usableMetals = type.isUsableMetalsOnly();
                if (usableMetals && metal.isUsable()) {
                    registerAnyMetalItem(registry, name, metal, type, anyMetalItems);
                }
                if (!usableMetals) {
                    registerAnyMetalItem(registry, name, metal, type, anyMetalItems);
                }
            }
        }

        allAnyMetalItems = anyMetalItems.build();
    }

    private static void registerAnyMetalItem(IForgeRegistry<Item> registry, String name, Metal metal,
                                             ItemRCAnyMetalType type, ImmutableList.Builder<Item> list) {
        Item metalType = register(registry, name,
                ItemRCAnyMetalType.Create(metal, type),
                CreativeTabsRC.CT_ITEMS);

        ItemRCAnyMetal metalItemType = (ItemRCAnyMetal) metalType;
        String path = metalItemType.getMetal().getRegistryName().getPath().toLowerCase();

        OreDictionary.registerOre(
                toPascalCaseAlt(type.toString().toLowerCase()) + toPascalCase(path),
                metalItemType);
        if (metal.getRegistryName().getPath().contains("wrought_iron") && ConfigTFC.General.MISC.dictionaryIron) {
            OreDictionary.registerOre(
                    toPascalCaseAlt(type.toString().toLowerCase()) + "Iron",
                    metalItemType);
        }

        list.add(metalType);
    }

    private static void registerToolItem(RegistryEvent.Register<Item> event) {
        ItemHealingAxe = new ItemRCHealingAxe();

        event.getRegistry().register(ItemHealingAxe);
    }

    private static void registerOreItemColor(final ColorHandlerEvent.Item event) {
        ImmutableList<Item> oreItems = getAllOreItems();
        if (oreItems == null || oreItems.isEmpty()) return;

        for (Item item : oreItems) {
            if (!(item instanceof ItemRCOre oreItem)) continue;

            int color = getOreColor(oreItem);

            IItemColor handler = (stack, tintIndex) -> {
                if (tintIndex != 0) return 0xFFFFFF;
                return new Color(color).brighter().getRGB();
            };

            event.getItemColors().registerItemColorHandler(handler, item);
        }
    }

    private static void registerMetalItemColor(final ColorHandlerEvent.Item event) {
        ImmutableList<Item> metalItems = getAllMetalItems();
        if (metalItems == null || metalItems.isEmpty()) return;

        for (Item item : metalItems) {
            if (!(item instanceof ItemRCMetal metalItem)) continue;

            int color = getMetalColor(metalItem.getMetal());

            IItemColor handler = (stack, tintIndex) -> {
                if (tintIndex != 0) return 0xFFFFFF;
                return new Color(color).brighter().getRGB();
            };

            event.getItemColors().registerItemColorHandler(handler, item);
        }
    }

    private static void registerToolItemColor(final ColorHandlerEvent.Item event) {
        ImmutableList<Item> metalItems = getAllToolItems();
        if (metalItems == null || metalItems.isEmpty()) return;

        for (Item item : metalItems) {
            if (!(item instanceof ItemRCTool metalItem)) continue;

            int color = getMetalColor(metalItem.getMetal());

            IItemColor handler = (stack, tintIndex) -> {
                if (tintIndex != 0) return 0xFFFFFF;
                return new Color(color).brighter().getRGB();
            };

            event.getItemColors().registerItemColorHandler(handler, item);
        }
    }

    private static void registerUniversalWeaponItemColor(final ColorHandlerEvent.Item event) {
        ImmutableList<Item> metalItems = getAllUniversalWeaponItems();
        if (metalItems == null || metalItems.isEmpty()) return;

        for (Item item : metalItems) {
            if (!(item instanceof ItemRCUniversalWeapon metalItem)) continue;

            int color = getMetalColor(metalItem.getMetal());

            IItemColor handler = (stack, tintIndex) -> {
                if (tintIndex != 0) return 0xFFFFFF;
                return new Color(color).brighter().getRGB();
            };

            event.getItemColors().registerItemColorHandler(handler, item);
        }
    }

    private static void registerLumberItemColor(final ColorHandlerEvent.Item event) {
        ImmutableList<Item> lumberItems = getAllLumberItems();
        if (lumberItems == null || lumberItems.isEmpty()) return;

        for (Item item : lumberItems) {
            if (!(item instanceof ItemRCLumber lumberItem)) continue;

            int color = lumberItem.getType().getColor();

            IItemColor handler = (stack, tintIndex) -> {
                if (tintIndex != 0) return 0xFFFFFF;
                return color;
            };

            event.getItemColors().registerItemColorHandler(handler, item);
        }
    }

    private static void registerAnyMetalItemColor(final ColorHandlerEvent.Item event) {
        ImmutableList<Item> metalItems = getAllAnyMetalItems();
        if (metalItems == null || metalItems.isEmpty()) return;

        for (Item item : metalItems) {
            if (!(item instanceof ItemRCAnyMetal metalItem)) continue;

            int color = getMetalColor(metalItem.getMetal());

            IItemColor handler = (stack, tintIndex) -> {
                if (tintIndex != 0) return 0xFFFFFF;
                return new Color(color).brighter().getRGB();
            };

            event.getItemColors().registerItemColorHandler(handler, item);
        }
    }

    private static void registerModels(ModelRegistryEvent event) {
        for (Item item : getAllOreItems()) {
            ItemRCOre oreItem = (ItemRCOre) item;
            ModelLoader.setCustomModelResourceLocation(oreItem, 0, new ModelResourceLocation(
                    new ResourceLocation(Tags.MODID, "ore/" + oreItem.getType().name().toLowerCase()), "inventory"));
        }

        for (Item item : getAllMetalItems()) {
            ItemRCMetal metalItem = (ItemRCMetal) item;
            ModelLoader.setCustomModelResourceLocation(metalItem, 0, new ModelResourceLocation(
                    new ResourceLocation(Tags.MODID, "metal/" + metalItem.getType().name().toLowerCase()),
                    "inventory"));
        }

        for (Item item : getAllToolItems()) {
            ItemRCTool metalItem = (ItemRCTool) item;
            ModelLoader.setCustomModelResourceLocation(metalItem, 0, new ModelResourceLocation(
                    new ResourceLocation(Tags.MODID, "metal/tool/" + metalItem.getType().name().toLowerCase()),
                    "inventory"));
        }

        for (Item item : getAllUniversalWeaponItems()) {
            ItemRCUniversalWeapon metalItem = (ItemRCUniversalWeapon) item;
            ModelLoader.setCustomModelResourceLocation(metalItem, 0, new ModelResourceLocation(
                    new ResourceLocation(Tags.MODID, "metal/tool/universal_weapon"),
                    "inventory"));
        }

        for (Item item : getAllRegularItems()) {
            ItemRC regularItem = (ItemRC) item;
            ModelLoader.setCustomModelResourceLocation(regularItem, 0, new ModelResourceLocation(
                    new ResourceLocation(Tags.MODID, "regular/" + regularItem.getType().name().toLowerCase()),
                    "inventory"));
        }

        for (Item item : getAllLumberItems()) {
            ItemRCLumber woodItem = (ItemRCLumber) item;
            ModelLoader.setCustomModelResourceLocation(woodItem, 0, new ModelResourceLocation(
                    new ResourceLocation(Tags.MODID, "wood/lumber"),
                    "inventory"));
        }

        for (Item item : getAllAnyMetalItems()) {
            ItemRCAnyMetal metalItem = (ItemRCAnyMetal) item;
            ModelLoader.setCustomModelResourceLocation(metalItem, 0, new ModelResourceLocation(
                    new ResourceLocation(Tags.MODID, "metal/" + metalItem.getType().name().toLowerCase()),
                    "inventory"));
        }

        // Healing Axe Model
        ModelLoader.setCustomModelResourceLocation(ItemHealingAxe, 0,
                new ModelResourceLocation(new ResourceLocation(Tags.MODID, "tools/healing_axe"), "inventory"));
    }

    public static ImmutableList<Item> getAllOreItems() {
        return allOreItems;
    }

    public static ImmutableList<Item> getAllMetalItems() {
        return allMetalItems;
    }

    public static ImmutableList<Item> getAllToolItems() {
        return allToolItems;
    }

    public static ImmutableList<Item> getAllUniversalWeaponItems() {
        return allUniversalWeaponItems;
    }

    public static ImmutableList<Item> getAllRegularItems() {
        return allRegularItems;
    }

    public static ImmutableList<Item> getAllLumberItems() {
        return allWoodItems;
    }

    public static ImmutableList<Item> getAllAnyMetalItems() {
        return allAnyMetalItems;
    }

    public static String toPascalCase(String input) {
        if (input == null || input.isEmpty()) return input;

        StringBuilder sb = new StringBuilder();
        boolean capitalizeNext = true;

        for (char c : input.toCharArray()) {
            if (c == '_') {
                capitalizeNext = true;
            } else {
                sb.append(capitalizeNext ? Character.toUpperCase(c) : c);
                capitalizeNext = false;
            }
        }

        return sb.toString();
    }

    public static String toPascalCaseAlt(String input) {
        if (input == null || input.isEmpty()) return input;

        StringBuilder sb = new StringBuilder();
        boolean capitalizeNext = true;

        for (char c : input.toCharArray()) {
            if (c == '_') {
                capitalizeNext = true;
            } else {
                sb.append(capitalizeNext ? Character.toUpperCase(c) : c);
                capitalizeNext = false;
            }
        }

        if (sb.length() == 0) return sb.toString();
        sb.setCharAt(0, Character.toLowerCase(sb.charAt(0)));
        return sb.toString();
    }

    public static String toTitleCase(String input) {
        if (input == null || input.isEmpty()) return input;

        StringBuilder sb = new StringBuilder();
        boolean capitalizeNext = true;

        for (char c : input.toCharArray()) {
            if (c == '_') {
                sb.append(' ');
                capitalizeNext = true;
            } else {
                sb.append(capitalizeNext ? Character.toUpperCase(c) : c);
                capitalizeNext = false;
            }
        }

        return sb.toString();
    }

    private static int getOreColor(ItemRCOre oreItem) {
        return oreItem.getProcessingType().getOreColor() & 0xFFFFFF;
    }

    private static int getMetalColor(Metal metal) {
        return metal.getColor() & 0xFFFFFF;
    }

    protected static <T extends Item> T register(IForgeRegistry<Item> r, String name, T item, CreativeTabs ct) {
        item.setRegistryName(Tags.MODID, name);
        item.setTranslationKey(Tags.MODID + "." + name.replace('/', '.'));
        item.setCreativeTab(ct);
        r.register(item);
        return item;
    }
}
