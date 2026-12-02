// Copyright © 2026 Tadeusz Stagraczyński (Szybka) — projekt serwera Bomisu.pl.
// Wszelkie prawa zastrzeżone. Kod do wglądu; kopiowanie, modyfikowanie i dalsze udostępnianie:
// wyłącznie na zasadach opisanych w LICENSE.md.

package pl.bomisu.wings.client.mixin;

import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import pl.bomisu.wings.client.WingsForBomisuClient;

@Mixin(EntityRenderDispatcher.class)
public abstract class EntityRenderDispatcherMixin {
    @Inject(
        method = "shouldRender(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/client/renderer/culling/Frustum;DDD)Z",
        at = @At("HEAD"),
        cancellable = true,
        require = 0
    )
    private <E extends Entity> void bomisuWings$hideOwnWings261And262(
        E entity,
        Frustum frustum,
        double camX,
        double camY,
        double camZ,
        CallbackInfoReturnable<Boolean> cir
    ) {
        if (WingsForBomisuClient.shouldHideEntity(entity)) {
            cir.setReturnValue(false);
        }
    }

    // © Tadeusz Stagraczyński (Szybka) · Bomisu.pl — wszelkie prawa zastrzeżone; zob. LICENSE.md.
    @Inject(
        method = "shouldRender(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/client/renderer/culling/Frustum;DDDF)Z",
        at = @At("HEAD"),
        cancellable = true,
        require = 0
    )
    private <E extends Entity> void bomisuWings$hideOwnWings263(
        E entity,
        Frustum frustum,
        double camX,
        double camY,
        double camZ,
        float partialTick,
        CallbackInfoReturnable<Boolean> cir
    ) {
        if (WingsForBomisuClient.shouldHideEntity(entity)) {
            cir.setReturnValue(false);
        }
    }
}
