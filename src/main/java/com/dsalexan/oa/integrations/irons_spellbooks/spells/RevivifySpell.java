package com.dsalexan.oa.integrations.irons_spellbooks.spells;

import com.dsalexan.oa.OA;
import com.dsalexan.oa.integrations.hardcorerevival.network.S2CHardcoreRevivalRescueProcessPacket;
import com.dsalexan.oa.integrations.irons_spellbooks.cost.SpellCostLoader;
import com.dsalexan.oa.network.NetworkHandler;

import io.redspace.ironsspellbooks.api.config.DefaultConfig;
import io.redspace.ironsspellbooks.api.magic.MagicData;
import io.redspace.ironsspellbooks.api.registry.SchoolRegistry;
import io.redspace.ironsspellbooks.api.spells.AbstractSpell;
import io.redspace.ironsspellbooks.api.spells.CastSource;
import io.redspace.ironsspellbooks.api.spells.CastType;
import io.redspace.ironsspellbooks.api.spells.SpellRarity;
import io.redspace.ironsspellbooks.api.util.Utils;
import io.redspace.ironsspellbooks.capabilities.magic.TargetEntityCastData;
import io.redspace.ironsspellbooks.network.spell.ClientboundHealParticles;
import io.redspace.ironsspellbooks.setup.Messages;
import net.blay09.mods.hardcorerevival.HardcoreRevival;
import net.blay09.mods.hardcorerevival.capability.HardcoreRevivalData;
import net.blay09.mods.hardcorerevival.config.HardcoreRevivalConfig;
import net.blay09.mods.hardcorerevival.handler.KnockoutSyncHandler;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraftforge.network.PacketDistributor;
import org.joml.Vector3f;

import javax.annotation.Nullable;
import java.util.*;

public class RevivifySpell extends AbstractSpell {
    private final ResourceLocation ID = ResourceLocation.fromNamespaceAndPath(OA.MOD_ID, "revivify");

    private final DefaultConfig defaultConfig = new DefaultConfig()
            .setMinRarity(SpellRarity.EPIC)
            .setSchoolResource(SchoolRegistry.HOLY_RESOURCE)
            .setMaxLevel(10)
            .setCooldownSeconds(120)
            .build();

    public RevivifySpell() {
        this.manaCostPerLevel = 20;
        this.baseSpellPower = 0;
        this.spellPowerPerLevel = 0;
        this.castTime = (int)(20 * 4.5f);
        this.baseManaCost = 100;
    }

    @Override
    public List<MutableComponent> getUniqueInfo(int spellLevel, LivingEntity caster) {
        return List.of(
                Component.translatable("spell." + OA.MOD_ID + ".revivify", getSpellPower(spellLevel, caster))
        );
    }

    @Override
    public ResourceLocation getSpellResource() {
        return ID;
    }

    @Override
    public DefaultConfig getDefaultConfig() {
        return defaultConfig;
    }

    @Override
    public CastType getCastType() {
        return CastType.LONG;
    }

    @Override
    public boolean checkPreCastConditions(Level level, int spellLevel, LivingEntity entity, MagicData playerMagicData) {
        // TODO: Get this constants from HardcoreRevival??? Or me own config??
        if (!Utils.preCastTargetHelper(level, entity, playerMagicData, this, (int)HardcoreRevivalConfig.getActive().rescueDistance, .35f, true, targetLivingEntity -> {
            if (!(targetLivingEntity instanceof Player player)) return false;

            // Check if the player is knocked out
            var revivalData = HardcoreRevival.getManager().getRevivalData(player);
            if (!revivalData.isKnockedOut()) return false;

            // Check if player + target have the required items to cast the spell
            // TODO: Show some message to the caster if they don't have the required items
            if (!canPaySpellCost(level, spellLevel, entity, playerMagicData, player)) return false;

            return true;
        })) return false;
        
        return super.checkPreCastConditions(level, spellLevel, entity, playerMagicData);
    }

    @Override
    public void onCast(Level world, int spellLevel, LivingEntity entity, CastSource castSource, MagicData playerMagicData) {
//        System.out.println("[DEBUG] Casting Revivify");
//
//        if (!world.isClientSide) {
//            String casterName = entity.getName().getString();
//            String message = MessageFormat.format("{0} casts Revivify!", casterName);
//            for (var player : world.players()) player.sendSystemMessage(Component.literal(message));
//        }
//
//        if (playerMagicData.getAdditionalCastData() instanceof TargetEntityCastData healTargetingData) {
//            var targetEntity = healTargetingData.getTarget((ServerLevel) world);
//            if (targetEntity != null) {
//                String casterName = entity.getName().getString();
//                String message = MessageFormat.format("{0} casts Revivify on {1}!", casterName, targetEntity.getName().getString());
//                for (var player : world.players()) player.sendSystemMessage(Component.literal(message));
//            } else {
//                String casterName = entity.getName().getString();
//                String message = MessageFormat.format("{0} casts Revivify ON WTF WHERE IS THE TARGET?????!", casterName);
//                for (var player : world.players()) player.sendSystemMessage(Component.literal(message));
//            }
//        }
        
        // TODO: Base debuff severity on spell level
        if (playerMagicData.getAdditionalCastData() instanceof TargetEntityCastData targetingData) {
            var targetEntity = targetingData.getTarget((ServerLevel) world);
            HardcoreRevival.getManager().finishRescue((Player)entity);
        }

        Messages.sendToPlayersTrackingEntity(new ClientboundHealParticles(entity.position()), entity, true);

        super.onCast(world, spellLevel, entity, castSource, playerMagicData);
    }

    @Nullable
    private LivingEntity findTarget(LivingEntity caster) {
        var target = Utils.raycastForEntity(caster.level(), caster, (int)HardcoreRevivalConfig.getActive().rescueDistance, true, 0.35f);
        if (target instanceof EntityHitResult entityHit && entityHit.getEntity() instanceof LivingEntity livingTarget) {
            return livingTarget;
        } else {
            return null;
        }
    }

    @Override
    public Vector3f getTargetingColor() {
        return new Vector3f(.85f, 0, 0);
    }

    @Override
    public void onServerPreCast(Level world, int spellLevel, LivingEntity entity, @Nullable MagicData playerMagicData) {
        if (playerMagicData.getAdditionalCastData() instanceof TargetEntityCastData targetingData) {
            Player target = (Player) targetingData.getTarget((ServerLevel) world);
            assert target != null;

            // Update rescue target for caster
            HardcoreRevivalData revivalData = HardcoreRevival.getManager().getRevivalData((Player) entity);
            revivalData.setRescueTarget(target);
            revivalData.setRescueTime(0);

            // Sync rescue progress with target
            NetworkHandler.CHANNEL.send(PacketDistributor.PLAYER.with(() -> (ServerPlayer) target),
                    new S2CHardcoreRevivalRescueProcessPacket(target.getId(), 0.1f));

            // Sync knockout with target
            var targetRevivalData = HardcoreRevival.getManager().getRevivalData(target);
            KnockoutSyncHandler.sendHardcoreRevivalData(target, target, targetRevivalData, true);
        }

        super.onServerPreCast(world, spellLevel, entity, playerMagicData);
    }

    @Override
    public void onServerCastTick(Level world, int spellLevel, LivingEntity entity, @Nullable MagicData playerMagicData) {
//        if (!world.isClientSide) {
//            String casterName = entity.getName().getString();
//            String message = MessageFormat.format("{0} is casting revivify!", casterName);
//            for (var player : world.players()) player.sendSystemMessage(Component.literal(message));
//        }

        Player player = (Player)entity;

        if (playerMagicData.getAdditionalCastData() instanceof TargetEntityCastData targetingData) {
            Player target = (Player) targetingData.getTarget((ServerLevel) world);
            assert target != null;

            // Stop rescuing if the player is out of range
            float dist = player.distanceTo(target);
            if (dist > HardcoreRevivalConfig.getActive().rescueDistance) {
//                HardcoreRevival.getManager().abortRescue(player);
                this.onServerCastComplete(world, spellLevel, player, playerMagicData, true);
            }
        }

        super.onServerCastTick(world, spellLevel, entity, playerMagicData);
    }

    @Override
    public void onServerCastComplete(Level world, int spellLevel, LivingEntity entity, MagicData playerMagicData, boolean cancelled) {
        if (cancelled) HardcoreRevival.getManager().abortRescue((Player)entity);

        // Consume the spell cost
        // TODO: Show message warning the spell cost was consumed
        consumeSpellCost(world, spellLevel, entity, playerMagicData);

        super.onServerCastComplete(world, spellLevel, entity, playerMagicData, cancelled);
    }

    public Player getTarget(Level world, LivingEntity entity, MagicData playerMagicData) {
        if (playerMagicData.getAdditionalCastData() instanceof TargetEntityCastData targetingData) {
            return (Player) targetingData.getTarget((ServerLevel) world);
        }
        
        return null;
    }

    /**
     * This method is used to check if the player has the required items to cast the spell.
     * @param world The world.
     * @param spellLevel The spell level.
     * @param entity The entity casting the spell.
     * @param playerMagicData The player magic data.
     * @return True if the player has the required items, false otherwise.
     */
    public boolean canPaySpellCost(Level world, int spellLevel, LivingEntity entity, MagicData playerMagicData, Player target) {
        var spellCost = SpellCostLoader.INSTANCE.getCostFor(ID);
        if (spellCost.isEmpty()) return true;
        Map<Item, Integer> spellCostRecipe = spellCost.get().getMap();
        
        Inventory playerInventory = ((Player)entity).getInventory();
        Inventory targetInventory = target.getInventory();
        
        // Check if all required counts are met
        for (Map.Entry<Item, Integer> entry : spellCostRecipe.entrySet()) {
            int available = countItemInInventory(playerInventory, entry.getKey()) + 
                           countItemInInventory(targetInventory, entry.getKey());
            if (available < entry.getValue()) return false;
        }
        
        return true;
    }

    /**
     * This method is used to consume the spell cost to cast the spell.
     * @param world The world.
     * @param spellLevel The spell level.
     * @param entity The entity casting the spell.
     * @param playerMagicData The player magic data.
     */
    public void consumeSpellCost(Level world, int spellLevel, LivingEntity entity, MagicData playerMagicData) {
        var spellCost = SpellCostLoader.INSTANCE.getCostFor(ID);
        if (spellCost.isEmpty()) return;
        Map<Item, Integer> spellCostRecipe = spellCost.get().getMap();
        
        Inventory playerInventory = ((Player)entity).getInventory();
        Inventory targetInventory = getTarget(world, entity, playerMagicData).getInventory();
        
        // Consume items (from both inventories)
        for (Map.Entry<Item, Integer> entry : spellCostRecipe.entrySet()) {
            int remaining = entry.getValue();
            remaining = consumeItem(playerInventory, entry.getKey(), remaining);
            if (remaining > 0) consumeItem(targetInventory, entry.getKey(), remaining);
        }
    }

    /**
     * This method is used to count the number of items in an inventory.
     * @param inv The inventory.
     * @param item The item.
     * @return The number of items in the inventory.
     */
    private int countItemInInventory(Inventory inv, Item item) {
        int count = 0;
        for (int i = 0; i < inv.getContainerSize(); i++) {
            ItemStack stack = inv.getItem(i);
            if (!stack.isEmpty() && stack.getItem() == item) count += stack.getCount();
        }
        return count;
    }

    /**
     * This method is used to consume an item from an inventory.
     * @param inv The inventory.
     * @param item The item.
     * @param count The number of items to consume.
     * @return The number of items remaining.
     */
    private static int consumeItem(Inventory inv, Item item, int count) {
        for (int i = 0; i < inv.getContainerSize() && count > 0; i++) {
            ItemStack stack = inv.getItem(i);
            if (!stack.isEmpty() && stack.getItem() == item) {
                int taken = Math.min(stack.getCount(), count);
                stack.shrink(taken);
                count -= taken;
            }
        }
        return count;
    }
}
