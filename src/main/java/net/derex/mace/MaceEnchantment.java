package net.derex.mace;

import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentTarget;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.ItemStack;

public class MaceEnchantment extends Enchantment {
    private final int maxLevel;

    public MaceEnchantment(Rarity rarity, int maxLevel) {
        super(rarity, EnchantmentTarget.WEAPON, new EquipmentSlot[]{EquipmentSlot.MAINHAND});
        this.maxLevel = maxLevel;
    }

    @Override public int getMaxLevel() { return maxLevel; }
    @Override public boolean isAcceptableItem(ItemStack stack) { return stack.getItem() instanceof MaceItem; }
}
