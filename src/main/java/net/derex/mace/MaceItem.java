package net.derex.mace;

import com.google.common.collect.ImmutableMultimap;
import com.google.common.collect.Multimap;
import net.minecraft.advancement.Advancement;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.EntityAttribute;
import net.minecraft.entity.attribute.EntityAttributeModifier;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.boss.dragon.EnderDragonEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroup;
import net.minecraft.item.ItemStack;
import net.minecraft.network.MessageType;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.text.LiteralText;
import net.minecraft.util.Util;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

public class MaceItem extends Item {
    private final Multimap<EntityAttribute, EntityAttributeModifier> modifiers;

    public MaceItem() {
        super(new Settings().group(ItemGroup.COMBAT).maxDamage(250));
        ImmutableMultimap.Builder<EntityAttribute, EntityAttributeModifier> builder = ImmutableMultimap.builder();
        builder.put(EntityAttributes.GENERIC_ATTACK_DAMAGE, new EntityAttributeModifier(ATTACK_DAMAGE_MODIFIER_ID,
                "Tool modifier", 5.0, EntityAttributeModifier.Operation.ADDITION));
        builder.put(EntityAttributes.GENERIC_ATTACK_SPEED, new EntityAttributeModifier(ATTACK_SPEED_MODIFIER_ID,
                "Tool modifier", -3.5, EntityAttributeModifier.Operation.ADDITION));
        this.modifiers = builder.build();
    }

    @Override
    public Multimap<EntityAttribute, EntityAttributeModifier> getAttributeModifiers(EquipmentSlot slot) {
        return slot == EquipmentSlot.MAINHAND ? modifiers : super.getAttributeModifiers(slot);
    }

    @Override
    public boolean postHit(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        stack.damage(1, attacker, e -> e.sendEquipmentBreakStatus(EquipmentSlot.MAINHAND));
        if (target.world instanceof ServerWorld) {
            smash((ServerWorld) target.world, stack, target, attacker);
        }
        return true;
    }

    private void smash(ServerWorld world, ItemStack stack, LivingEntity target, LivingEntity attacker) {
        double fall = attacker.fallDistance;
        attacker.fallDistance = 0F;
        if (fall <= 1.5) return;

        // 4 per block for the first 3, 2 for the next 5, then 1 (formula of the original mod)
        double density = 0.5 * EnchantmentHelper.getLevel(MaceMod.DENSITY, stack);
        double damage = (1.0 + density) * (4.0 * Math.min(fall, 3.0) + 2.0 * Math.min(fall - 3.0, 5.0) + (fall - 8.0));
        boolean breach = EnchantmentHelper.getLevel(MaceMod.BREACH, stack) > 0;
        target.damage(DamageSource.GENERIC, (float) (breach ? damage * 1.15 : damage));
        if (target instanceof EnderDragonEntity) target.damage(DamageSource.GENERIC, (float) damage);

        world.spawnParticles(ParticleTypes.EXPLOSION, target.getX(), target.getY() + 1.5, target.getZ(), 25, 4.0, 0.0, 4.0, 1.0);
        SoundEvent sound = !target.isOnGround() ? MaceMod.SMASH_AIR : fall > 5.0 ? MaceMod.SMASH_HEAVY : MaceMod.SMASH_GROUND;
        world.playSound(null, new BlockPos(target.getX(), target.getY(), target.getZ()), sound, SoundCategory.NEUTRAL, 1F, 1F);

        int wind = EnchantmentHelper.getLevel(MaceMod.WIND_BURST, stack);
        if (wind > 0) {
            Vec3d velocity = attacker.getVelocity();
            attacker.setVelocity(velocity.x, 1.0 + wind * 0.1, velocity.z);
            attacker.velocityModified = true;
            target.fallDistance = 0F;
        }

        if (world.getGameRules().getBoolean(MaceMod.DEBUG)) {
            world.getServer().getPlayerManager().broadcastChatMessage(
                    new LiteralText("[Debug] Fall: " + fall + " / Mace damage: " + damage), MessageType.SYSTEM, Util.NIL_UUID);
        }

        if (damage >= 100.0 && attacker instanceof ServerPlayerEntity) {
            Advancement advancement = world.getServer().getAdvancementLoader().get(MaceMod.id("over_overkill"));
            if (advancement != null) {
                ((ServerPlayerEntity) attacker).getAdvancementTracker().grantCriterion(advancement, "over_overkill");
            }
        }
    }

    @Override
    public boolean postMine(ItemStack stack, World world, BlockState state, BlockPos pos, LivingEntity miner) {
        stack.damage(1, miner, e -> e.sendEquipmentBreakStatus(EquipmentSlot.MAINHAND));
        return true;
    }

    @Override
    public float getMiningSpeedMultiplier(ItemStack stack, BlockState state) {
        return 6.0F;
    }

    // Like a stone-level tool: everything except blocks that need iron or diamond.
    @Override
    public boolean isSuitableFor(BlockState state) {
        return !(state.isOf(Blocks.OBSIDIAN) || state.isOf(Blocks.CRYING_OBSIDIAN) || state.isOf(Blocks.ANCIENT_DEBRIS)
                || state.isOf(Blocks.NETHERITE_BLOCK) || state.isOf(Blocks.RESPAWN_ANCHOR) || state.isOf(Blocks.DIAMOND_ORE)
                || state.isOf(Blocks.DIAMOND_BLOCK) || state.isOf(Blocks.EMERALD_ORE) || state.isOf(Blocks.EMERALD_BLOCK)
                || state.isOf(Blocks.GOLD_ORE) || state.isOf(Blocks.GOLD_BLOCK) || state.isOf(Blocks.REDSTONE_ORE));
    }

    @Override
    public int getEnchantability() {
        return 14;
    }
}
