package com.example.dupemod.mixin.client;

import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/** Exposes the screen's top-left corner (it moves when the recipe book is opened). */
@Mixin(AbstractContainerScreen.class)
public interface AbstractContainerScreenAccessor {
    @Accessor("leftPos")
    int dupemod$getLeftPos();

    @Accessor("topPos")
    int dupemod$getTopPos();
}
