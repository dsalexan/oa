package com.dsalexan.oa;

import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.RangedAttribute;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModAttributes {
    public static final DeferredRegister<Attribute> ATTRIBUTES = DeferredRegister.create(ForgeRegistries.ATTRIBUTES, OAMod.MOD_ID);

    public static final RegistryObject<Attribute> THORNS = ATTRIBUTES.register("thorns", () ->
            new RangedAttribute("attribute.name.oa.thorns", 0.0D, 0.0D, 100.0D).setSyncable(true)
    );

    public static final RegistryObject<Attribute> DAMAGE_ABSORPTION = ATTRIBUTES.register("damage_absorption", () ->
            new RangedAttribute("attribute.name.oa.damage_absorption", 0.0D, 0.0D, 1.0D).setSyncable(true)
    );
}
