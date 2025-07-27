package com.dsalexan.oa.integrations.irons_spellbooks.cost;

import net.minecraft.resources.ResourceLocation;

public class SpellCostIngredient {
    public String item;
    public int count;

    public ResourceLocation getItem() {
        return new ResourceLocation(item);
    }
}
