package oas.dreyka.oascore.fixture.a.mixin;

import oas.dreyka.oascore.fixture.api.FixtureApi;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Marks the greeting, so the log shows that the mixins of a test mod are applied. */
@Mixin(FixtureApi.class)
abstract class FixtureApiMixin {
    @Inject(method = "greet", at = @At("RETURN"), cancellable = true)
    private static void oascoreFixture$markGreeting(String caller, CallbackInfoReturnable<String> result) {
        result.setReturnValue(result.getReturnValue() + " through the fixture mixin");
    }
}
