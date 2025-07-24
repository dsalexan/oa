package com.dsalexan.oa.client;

import com.dsalexan.oa.OAMod;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraftforge.client.settings.KeyConflictContext;

public class Keybindings {
    public static final Keybindings INSTANCE = new Keybindings();

    private Keybindings(){}

    public static final String CATEGORY = "key.categories." + OAMod.MOD_ID;

    public final KeyMapping damageAbsorptionKey = new KeyMapping(
            "key." + OAMod.MOD_ID + ".damage_absorption",
            KeyConflictContext.IN_GAME,
            InputConstants.getKey(InputConstants.KEY_P, -1),
            CATEGORY
    );
}
