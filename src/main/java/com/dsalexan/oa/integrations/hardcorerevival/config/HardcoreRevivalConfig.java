package com.dsalexan.oa.integrations.hardcorerevival.config;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.damagesource.DamageType;

import java.util.Collections;
import java.util.List;
import java.util.Map;

//@Mod.EventBusSubscriber(modid = OA.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD)
public class HardcoreRevivalConfig {
    // SINGLETON
    private static HardcoreRevivalConfig INSTANCE;
    public static HardcoreRevivalConfig get() { return INSTANCE; }
    public static void set(HardcoreRevivalConfig cfg) { INSTANCE = cfg; }

    // Revive
    public List<CostEntry> reviveCost = Collections.emptyList();
    // TODO: pre requisite item
    // TODO: revival distance
    // TODO: casting time (action ticks)
    // TODO: cooldown

    // Instant-death
    public List<TagKey<DamageType>> instantDeathSources;

    // Post-revive grace
    public Grace postReviveGrace;

    // Ghost settings
    public GhostSettings ghost;

    // Sound mappings
    public Map<String, ResourceLocation> soundMappings;

    // Rescue attempt settings
    public int rescueAttemptTickInterval = 10; // Default: half a second (10 ticks), should reduce server load
}
