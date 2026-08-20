package tfcreborncore.objects.items;

import javax.annotation.Nonnull;

import net.dries007.tfc.api.capability.food.FoodData;
import net.dries007.tfc.api.capability.food.IFoodStatsTFC;
import net.dries007.tfc.api.capability.food.NutritionStats;
import net.dries007.tfc.api.capability.size.Size;
import net.dries007.tfc.api.capability.size.Weight;
import net.dries007.tfc.objects.items.ItemTFC;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.FoodStats;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraft.world.World;

import org.jetbrains.annotations.NotNull;

import tfcreborncore.Tags;
import tfcreborncore.objects.CreativeTabsRC;

public class ItemRCHealingAxe extends ItemTFC {

    public ItemRCHealingAxe() {
        super();
        setRegistryName(Tags.MODID, "tool/healing_axe");
        setTranslationKey(Tags.MODID + "tool/healing_axe");
        setCreativeTab(CreativeTabsRC.CT_ITEMS);
    }

    @Override
    public void onUpdate(ItemStack stack, World world, Entity entity, int itemSlot, boolean isSelected) {
        if (world.isRemote || !isSelected || !(entity instanceof EntityPlayer player)) return;

        if (world.rand.nextInt(100) == 1) {
            FoodStats stats = player.getFoodStats();
            IFoodStatsTFC statsTFC = (IFoodStatsTFC) stats;

            NutritionStats nutrition = statsTFC.getNutrition();

            nutrition.addNutrients(new FoodData(4, 0, 2, 0.5F, 0.5F, 0.5F, 0.5F, 0.5F, 0));

            statsTFC.addThirst(getFoodAmount(statsTFC.getThirst(), 2.5F, 100.0F));
            stats.setFoodLevel(Math.min(stats.getFoodLevel() + 2, 20));
            stats.setFoodSaturationLevel(Math.min(stats.getSaturationLevel() + 0.5F, 5.0F));
        }
    }

    @Override
    public @NotNull Size getSize(@NotNull ItemStack itemStack) {
        return Size.LARGE;
    }

    @Override
    public @NotNull Weight getWeight(@NotNull ItemStack itemStack) {
        return Weight.HEAVY;
    }

    @Override
    public boolean canStack(@NotNull ItemStack stack) {
        return false;
    }

    @Override
    @Nonnull
    public String getItemStackDisplayName(@Nonnull ItemStack stack) {
        return new TextComponentTranslation("item.tfcreborncore.tool.healing_axe.name").getFormattedText();
    }

    private float getFoodAmount(float currentAmount, float toAdd, float limit) {
        return Math.min(toAdd, limit - currentAmount);
    }
}
