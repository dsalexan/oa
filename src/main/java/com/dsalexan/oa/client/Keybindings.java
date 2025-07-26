package com.dsalexan.oa.client;

import com.dsalexan.oa.OA;

public class Keybindings {
    public static final Keybindings INSTANCE = new Keybindings();

    private Keybindings(){}

    public static final String CATEGORY = "key.categories." + OA.MOD_ID;

    // public final KeyMapping damageAbsorptionKey = new KeyMapping(
    //         "key." + OA.MOD_ID + ".damage_absorption",
    //         KeyConflictContext.IN_GAME,
    //         InputConstants.getKey(InputConstants.KEY_P, -1),
    //         CATEGORY
    // );
}
