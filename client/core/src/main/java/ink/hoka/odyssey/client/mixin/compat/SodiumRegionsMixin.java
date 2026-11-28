package ink.hoka.odyssey.client.mixin.compat;

import net.caffeinemc.mods.sodium.client.gl.arena.staging.StagingBuffer;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 0.96: RenderRegionManager.update каждый кадр перебирает ВСЕ области (в высоком мире — тысячи), только чтобы снять
 * ресурсы с опустевших. Это 11% времени кадра в профиле. Смена промежуточного буфера (flip) нужна каждый кадр — её
 * делаем всегда, а перебор областей — раз в {@link #hoka$EVERY} кадров (пустая область поживёт на 7 кадров дольше).
 */
@Pseudo
@Mixin(targets = "net.caffeinemc.mods.sodium.client.render.chunk.region.RenderRegionManager", remap = false)
public abstract class SodiumRegionsMixin {

    @Shadow(remap = false) @Final private StagingBuffer stagingBuffer;
    @Unique private static final int hoka$EVERY = 8;
    @Unique private int hoka$frame;

    @Inject(method = "update", at = @At("HEAD"), cancellable = true, remap = false)
    private void hoka$throttle(CallbackInfo ci) {
        if (++hoka$frame % hoka$EVERY == 0) return;                      // этот кадр — как у Sodium (flip + перебор)
        stagingBuffer.flip();
        ci.cancel();
    }
}
