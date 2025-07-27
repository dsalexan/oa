package com.dsalexan.oa;

import com.dsalexan.oa.integrations.irons_spellbooks.spells.SpellRegistry;

import dev.emi.emi.api.EmiEntrypoint;
import dev.emi.emi.api.EmiPlugin;
import dev.emi.emi.api.EmiRegistry;
import dev.emi.emi.api.recipe.BasicEmiRecipe;
import dev.emi.emi.api.recipe.EmiInfoRecipe;
import dev.emi.emi.api.recipe.EmiRecipe;
import dev.emi.emi.api.recipe.VanillaEmiRecipeCategories;
import dev.emi.emi.api.stack.EmiIngredient;
import dev.emi.emi.api.stack.EmiStack;

import dev.emi.emi.api.widget.WidgetHolder;
import io.redspace.ironsspellbooks.api.spells.ISpellContainer;
import io.redspace.ironsspellbooks.registries.ItemRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import org.checkerframework.checker.signature.qual.Identifier;
import org.w3c.dom.Text;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.function.Supplier;
import java.util.stream.IntStream;

@EmiEntrypoint
public class OAEMIPlugin implements EmiPlugin {
    /**
     * The core method through which information is registered for EMI.
     * This includes recipe categories, recipes, recipe handlers.
     *
     * @param registry
     * @see {@link EmiRegistry}
     */
    @Override
    public void register(EmiRegistry registry) {
//        ItemStack revivifyScroll = new ItemStack(ItemRegistry.SCROLL.get());
//        ISpellContainer.createScrollContainer(SpellRegistry.REVIVIFY.get(), 1, revivifyScroll);
//
//        ItemStack greaterHealScroll = new ItemStack(ItemRegistry.SCROLL.get());
//        ISpellContainer.createScrollContainer(io.redspace.ironsspellbooks.api.registry.SpellRegistry.GREATER_HEAL_SPELL.get(), 1, greaterHealScroll);
//
//        EmiStack emiStack = EmiStack.of(revivifyScroll);
//        List<EmiIngredient> relatedStacks = List.of(emiStack);
//
//        System.out.print("[EMI] Should be working I guess");
//
//        List<Component> info = List.of(
//                Component.translatable("emi.info.soul_reaper.title"),
//                Component.translatable("emi.info.soul_reaper.location"),
//                Component.translatable("emi.info.soul_reaper.rarity"),
//                Component.translatable("emi.info.soul_reaper.effect")
//        );
//
//        EmiInfoRecipe emiInfoRecipe = new EmiInfoRecipe(
//                relatedStacks,
//                info,
//                ResourceLocation.fromNamespaceAndPath(OA.MOD_ID, "revivify_scroll")
//        );
//
//        registry.addRecipe(emiInfoRecipe);


//        SpellRegistry.SPELLS.getEntries().forEach(abstractSpellRegistryObject -> {
//            var spell = abstractSpellRegistryObject.get();
//            var list = new ArrayList<ItemStack>();
//            IntStream.rangeClosed(spell.getMinLevel(), spell.getMaxLevel())
//                    .forEach((spellLevel) -> {
//                        var scrollStack = new ItemStack(ItemRegistry.SCROLL.get());
//                        ISpellContainer.createScrollContainer(spell, spellLevel, scrollStack);
//                        list.add(scrollStack);
//                    });
//
////            registry.addRecipe(new EmiInfoRecipe(Arrays.stream(items).map(o -> (EmiIngredient) switch (o) {
////                case Supplier<?>s -> EmiStack.of((Item) s.get());
////                case Item i -> EmiStack.of(i);
////                    default -> throw new IllegalStateException("Unexpected value: " + o);
////            }).toList(), List.of(Component.translatable(FarmersDelight.MODID + ".jei.info." + name)),
////                    res("/info/" + name + "/" + extraName)));
//        });

//        EmiStack specialDust = EmiStack.of(ItemRegistry.SCROLL.get());
//        specialDust.set(List.of(
//                Text.literal("Used for crafting magical items."),
//                Text.literal("Handle with care!")
//        ));
//        registry.addEmiStack(specialDust);
    }

//    private static final IIngredientSubtypeInterpreter<ItemStack> SCROLL_INTERPRETER = (stack, context) -> {
//        if (stack.hasTag()) {
//            var ss = ISpellContainer.get(stack).getSpellAtIndex(0);
//            return String.format("scroll:%s:%d", ss.getSpell().getSpellId(), ss.getLevel());
//        }
//
//        return IIngredientSubtypeInterpreter.NONE;
//    };
}
