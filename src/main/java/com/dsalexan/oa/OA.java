package com.dsalexan.oa;

import com.dsalexan.oa.commands.PartyCommand;
import com.dsalexan.oa.config.CommonConfig;
import com.dsalexan.oa.integrations.hardcorerevival.config.HardcoreRevivalConfigLoader;
import com.dsalexan.oa.integrations.irons_spellbooks.cost.SpellCostLoader;
import com.dsalexan.oa.integrations.irons_spellbooks.spells.SpellRegistry;
import com.dsalexan.oa.network.NetworkHandler;
import com.mojang.logging.LogUtils;

import net.minecraft.world.entity.EntityType;

import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.AddReloadListenerEvent;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.entity.EntityAttributeModificationEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

import org.slf4j.Logger;

// The value here should match an entry in the META-INF/mods.toml file
@Mod(OA.MOD_ID)
public class OA {
    // Define mod id in a common place for everything to reference
    public static final String MOD_ID = "oa";
    // Directly reference a slf4j logger
    public static final Logger LOGGER = LogUtils.getLogger();

    public OA(FMLJavaModLoadingContext context)
    {
        HardcoreRevivalConfigLoader.init();

        // Get the MOD event bus statically.
        IEventBus modEventBus = context.getModEventBus();

        // --- MOD LOADING PHASE EVENTS ---

        // Register DeferredRegisters
        AttributeRegistry.ATTRIBUTES.register(modEventBus);
        SpellRegistry.SPELLS.register(modEventBus);

        // Register instance method listeners
        modEventBus.addListener(this::onEntityAttributeModification);
        modEventBus.addListener(this::onFMLCommonSetup);

        // --- IN-PLAY PHASE EVENTS ---
        // Register listeners for the main FORGE event bus
        MinecraftForge.EVENT_BUS.addListener(this::onRegisterCommands);
        MinecraftForge.EVENT_BUS.addListener(this::onDataReload);

        context.registerConfig(ModConfig.Type.COMMON, CommonConfig.COMMON_SPEC);
    }

    private void onEntityAttributeModification(EntityAttributeModificationEvent event) {
        // add attributes to players
        if (event.getTypes().contains(EntityType.PLAYER)) {
            event.add(EntityType.PLAYER, AttributeRegistry.THORNS.get());
            event.add(EntityType.PLAYER, AttributeRegistry.DAMAGE_ABSORPTION.get());
        }
    }

    private void onRegisterCommands(RegisterCommandsEvent event) {
        event.getDispatcher().register(PartyCommand.register());
    }

    private void onFMLCommonSetup(final FMLCommonSetupEvent event) {
        event.enqueueWork(NetworkHandler::register);
    }


    private void onDataReload(AddReloadListenerEvent event) {
        event.addListener(SpellCostLoader.INSTANCE);
    }

}
