package com.dsalexan.oa.integrations.irons_spellbooks.cost;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class SpellCostLoader extends SimpleJsonResourceReloadListener {
    public static final SpellCostLoader INSTANCE = new SpellCostLoader();
    private static final Gson GSON = new Gson();

    private final Map<ResourceLocation, SpellCost> spellCosts = new HashMap<>();

    public SpellCostLoader() {
        super(new Gson(), "spell_costs");
    }

    @Override
    protected void apply(Map<ResourceLocation, JsonElement> map, ResourceManager rm, ProfilerFiller profiler) {
        spellCosts.clear();
        for (JsonElement je : map.values()) {
            SpellCost spellCost = GSON.fromJson(je, SpellCost.class);
            spellCosts.put(spellCost.getSpell(), spellCost);
        }
    }

    public Optional<SpellCost> getCostFor(ResourceLocation spell) {
        return Optional.ofNullable(spellCosts.get(spell));
    }
}
