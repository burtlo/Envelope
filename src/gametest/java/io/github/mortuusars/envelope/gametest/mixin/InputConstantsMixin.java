package io.github.mortuusars.envelope.gametest.mixin;

import com.mojang.blaze3d.platform.InputConstants;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * The gametest API resets every key binding before the tests. Bindings some other mods add have no default name
 * there, which crashed the game before the first test. They count as unbound instead.
 */
@Mixin(InputConstants.class)
public class InputConstantsMixin {
    @Inject(method = "getKey(Ljava/lang/String;)Lcom/mojang/blaze3d/platform/InputConstants$Key;", at = @At("HEAD"), cancellable = true)
    private static void envelopeGametest$unboundWithoutName(String name, CallbackInfoReturnable<InputConstants.Key> cir) {
        if (name == null) {
            cir.setReturnValue(InputConstants.UNKNOWN);
        }
    }
}
