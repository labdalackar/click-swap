package com.clickswap.mixin;

import com.clickswap.ClickSwapClient;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/**
 * The game turns a physical key/mouse button into a key mapping (attack / use) in these two
 * static methods. We swap mouse button 0 and 1 right before that lookup while swapping is active.
 * Menus are not affected because they do not go through KeyMapping.
 */
@Mixin(KeyMapping.class)
public abstract class KeyMappingMixin {
    @ModifyVariable(method = "click", at = @At("HEAD"), argsOnly = true)
    private static InputConstants.Key clickswap$click(InputConstants.Key key) {
        return ClickSwapClient.remap(key);
    }

    @ModifyVariable(method = "set", at = @At("HEAD"), argsOnly = true)
    private static InputConstants.Key clickswap$set(InputConstants.Key key) {
        return ClickSwapClient.remap(key);
    }
}
