package com.dsalexan.oa.config;

import com.dsalexan.oa.OA;
import net.minecraftforge.common.ForgeConfigSpec;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.config.ModConfigEvent;

@Mod.EventBusSubscriber(modid = OA.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD)
public class CommonConfig {
    private static final ForgeConfigSpec.Builder BUILDER = new ForgeConfigSpec.Builder();

    public static final ForgeConfigSpec.DoubleValue DAMAGE_ABSORPTION_RANGE = BUILDER
            .comment("Maximum reach (in block) for damage absorption effect")
            .defineInRange("damageAbsorptionRange", 3.0D, 1.0D, 20.0D);
    public static final ForgeConfigSpec.IntValue DAMAGE_ABSORPTION_MARK_RANGE = BUILDER
            .comment("Maximum reach (in blocks) for marking protected players")
            .defineInRange("damageAbsorptionMarkRange", 20, 5, 100);
    
    public static final ForgeConfigSpec.IntValue PARTY_DISTANT_THRESHOLD = BUILDER
            .comment("Distance (in blocks) at which party members are considered 'too distant' for general party side effects")
            .defineInRange("partyDistantThreshold", 20, 1, 1000);
    
    public static final ForgeConfigSpec.IntValue PARTY_XP_SHARE_DISTANCE_THRESHOLD = BUILDER
            .comment("Distance (in blocks) at which party members are considered 'too distant' for xp sharing")
            .defineInRange("partyXpShareDistanceThreshold", 100, 1, 1000);
    
    public static final ForgeConfigSpec.DoubleValue PARTY_XP_SHARE_FACTOR = BUILDER
            .comment("Factor of XP that gets shared among party members (0-1). 1 means all XP is shared, 0 means no XP sharing")
            .defineInRange("partyXpShareFactor", 1f, 0, 1);

    public static final ForgeConfigSpec COMMON_SPEC = BUILDER.build();

    public static double damageAbsorptionRange;
    public static int damageAbsorptionMarkRange;
    
    public static int partyDistantThreshold;
    public static int partyXpShareDistanceThreshold;
    public static double partyXpShareFactor;

    static {
        BUILDER.comment("General settings for protecting players");
    }

    @SubscribeEvent
    static void onModConfig(final ModConfigEvent event) {
        damageAbsorptionRange = DAMAGE_ABSORPTION_RANGE.get();
        damageAbsorptionMarkRange = DAMAGE_ABSORPTION_MARK_RANGE.get();

        partyDistantThreshold = PARTY_DISTANT_THRESHOLD.get();
        partyXpShareDistanceThreshold = PARTY_XP_SHARE_DISTANCE_THRESHOLD.get();
        partyXpShareFactor = PARTY_XP_SHARE_FACTOR.get();
    }
}
