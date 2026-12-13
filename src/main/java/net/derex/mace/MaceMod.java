package net.derex.mace;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.gamerule.v1.GameRuleFactory;
import net.fabricmc.fabric.api.gamerule.v1.GameRuleRegistry;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.item.Item;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.Identifier;
import net.minecraft.util.registry.Registry;
import net.minecraft.world.GameRules;

public class MaceMod implements ModInitializer {
    public static final String ID = "mace_backport";
    public static Item MACE;
    public static Enchantment BREACH, DENSITY, WIND_BURST;
    public static SoundEvent SMASH_GROUND, SMASH_AIR, SMASH_HEAVY;
    public static GameRules.Key<GameRules.BooleanRule> DEBUG;

    @Override
    public void onInitialize() {
        MACE = Registry.register(Registry.ITEM, id("mace"), new MaceItem());
        BREACH = enchantment("breach", new MaceEnchantment(Enchantment.Rarity.RARE, 4));
        DENSITY = enchantment("density", new MaceEnchantment(Enchantment.Rarity.COMMON, 5));
        WIND_BURST = enchantment("wind_burst", new MaceEnchantment(Enchantment.Rarity.VERY_RARE, 3));
        SMASH_GROUND = sound("mace_smash_ground");
        SMASH_AIR = sound("mace_smash_air");
        SMASH_HEAVY = sound("mace_smash_ground_heavy");
        DEBUG = GameRuleRegistry.register("maceDebugMode", GameRules.Category.UPDATES, GameRuleFactory.createBooleanRule(false));
    }

    public static Identifier id(String path) {
        return new Identifier(ID, path);
    }

    private static Enchantment enchantment(String name, Enchantment enchantment) {
        return Registry.register(Registry.ENCHANTMENT, id(name), enchantment);
    }

    private static SoundEvent sound(String name) {
        return Registry.register(Registry.SOUND_EVENT, id(name), new SoundEvent(id(name)));
    }
}
