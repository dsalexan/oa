package com.dsalexan.oa.config;

import com.dsalexan.oa.OAMod;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.common.ForgeConfigSpec;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.config.ModConfigEvent;
import net.minecraftforge.registries.ForgeRegistries;

@Mod.EventBusSubscriber(modid = OAMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD)
public class CommonConfig {
    private static final ForgeConfigSpec.Builder BUILDER = new ForgeConfigSpec.Builder();

    public static final ForgeConfigSpec.DoubleValue DAMAGE_ABSORPTION_RANGE = BUILDER
            .comment("Maximum reach (in block) for damage absorption effect")
            .defineInRange("damageAbsorptionRange", 3.0D, 1.0D, 20.0D);
    public static final ForgeConfigSpec.IntValue DAMAGE_ABSORPTION_MARK_RANGE = BUILDER
            .comment("Maximum reach (in blocks) for marking protected players")
            .defineInRange("damageAbsorptionMarkRange", 20, 5, 100);;

    public static final ForgeConfigSpec COMMON_SPEC = BUILDER.build();

    public static double damageAbsorptionRange;
    public static int damageAbsorptionMarkRange;

    static {
        BUILDER.comment("General settings for protecting players");
    }

    @SubscribeEvent
    static void onModConfig(final ModConfigEvent event) {
        damageAbsorptionRange = DAMAGE_ABSORPTION_RANGE.get();
        damageAbsorptionMarkRange = DAMAGE_ABSORPTION_MARK_RANGE.get();
    }
}
