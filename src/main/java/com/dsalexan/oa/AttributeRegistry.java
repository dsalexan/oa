package com.dsalexan.oa;

import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.RangedAttribute;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class AttributeRegistry {
    public static final DeferredRegister<Attribute> ATTRIBUTES = DeferredRegister.create(ForgeRegistries.ATTRIBUTES, OA.MOD_ID);

    public static RegistryObject<Attribute> registerAttribute(String name, Attribute attribute) {
        return ATTRIBUTES.register(name, () -> attribute);
    }

    public static final RegistryObject<Attribute> THORNS = registerAttribute(
            "thorns",
            new RangedAttribute("attribute.name." + OA.MOD_ID + ".thorns", 0.0D, 0.0D, 100.0D)
                    .setSyncable(true)
    );

    public static final RegistryObject<Attribute> DAMAGE_ABSORPTION = registerAttribute(
            "damage_absorption",
            new RangedAttribute("attribute.name." + OA.MOD_ID + ".damage_absorption", 0.0D, 0.0D, 1.0D)
                    .setSyncable(true)
    );
}
