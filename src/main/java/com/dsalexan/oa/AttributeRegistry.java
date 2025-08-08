package com.dsalexan.oa;

import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.RangedAttribute;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import org.w3c.dom.ranges.Range;

import java.text.MessageFormat;

public class AttributeRegistry {
    public static final DeferredRegister<Attribute> ATTRIBUTES = DeferredRegister.create(ForgeRegistries.ATTRIBUTES, OA.MOD_ID);

    private static String generateDescriptionID(String name) { return MessageFormat.format("attribute.name.{0}.{1}", OA.MOD_ID, name); }
    private static RegistryObject<Attribute> registerAttribute(String name, Attribute attribute) { return ATTRIBUTES.register(name, () -> attribute); }
    private static RegistryObject<Attribute> registerRangedAttribute(String name,
                                                                     double defaultValue,
                                                                     double min,
                                                                     double max) { return registerAttribute(name, new RangedAttribute(generateDescriptionID(name), defaultValue, min, max).setSyncable(true)); }

    public static final RegistryObject<Attribute> THORNS = registerRangedAttribute("thorns", 0.0D, 0.0D, 100.0D);
    public static final RegistryObject<Attribute> DAMAGE_ABSORPTION = registerRangedAttribute("damage_absorption", 0.0D, 0.0D, 1.0D);
}
