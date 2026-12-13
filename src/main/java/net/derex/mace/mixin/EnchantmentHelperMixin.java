package net.derex.mace.mixin;

import net.derex.mace.MaceEnchantment;
import net.derex.mace.MaceItem;
import net.derex.mace.MaceMod;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.enchantment.EnchantmentLevelEntry;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;

/** Keeps mace enchantments off swords in the enchanting table and offers them for the mace. */
@Mixin(EnchantmentHelper.class)
public abstract class EnchantmentHelperMixin {
    @Inject(method = "getPossibleEntries", at = @At("RETURN"))
    private static void mace$entries(int power, ItemStack stack, boolean treasure, CallbackInfoReturnable<List<EnchantmentLevelEntry>> cir) {
        if (stack.getItem() == Items.BOOK) return;
        List<EnchantmentLevelEntry> entries = cir.getReturnValue();
        if (!(stack.getItem() instanceof MaceItem)) {
            entries.removeIf(entry -> entry.enchantment instanceof MaceEnchantment);
            return;
        }
        for (Enchantment enchantment : new Enchantment[]{MaceMod.BREACH, MaceMod.DENSITY, MaceMod.WIND_BURST}) {
            for (int level = enchantment.getMaxLevel(); level >= 1; level--) {
                if (power >= enchantment.getMinPower(level) && power <= enchantment.getMaxPower(level)) {
                    entries.add(new EnchantmentLevelEntry(enchantment, level));
                    break;
                }
            }
        }
    }
}
