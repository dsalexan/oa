package com.dsalexan.oa.integrations.irons_spellbooks.cost;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraftforge.registries.ForgeRegistries;

/**
 * This class is used to store the spell cost recipe.
 */
public class SpellCost {
    public String spell;
    public List<SpellCostIngredient> cost;

    public ResourceLocation getSpell() {
        return new ResourceLocation(spell);
    }

    /**
     * This method is used to get the spell cost map for checking if the player has the required items.
     * @return The spell cost map.
     */
    public Map<Item, Integer> getMap() {        
        Map<Item, Integer> spellCost = new HashMap<>();
        for (SpellCostIngredient ing : cost) {
            Item item = ForgeRegistries.ITEMS.getValue(ing.getItem());
            if (item != null) spellCost.put(item, ing.count);
        }
        return spellCost;
    }
}
