package io.github.mortuusars.envelope.gametest.mixin;

import fuzs.forgeconfigapiport.fabric.fml.config.ConfigTracker;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * A client that leaves a remote server unloads the server configs. In these tests that server runs in the same process
 * and still uses them, so it could crash in the ticks before it stops. The server unloads them itself.
 */
@Mixin(ConfigTracker.class)
public class ConfigTrackerMixin {
    @Inject(method = "unloadConfigs(Lfuzs/forgeconfigapiport/fabric/fml/config/ModConfig$Type;)V", at = @At("HEAD"), cancellable = true)
    private void envelopeGametest$keepWhileServerRuns(CallbackInfo ci) {
        if (Minecraft.getInstance().isSameThread()) {
            ci.cancel();
        }
    }
}
