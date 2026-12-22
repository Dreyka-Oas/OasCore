package oas.dreyka.oascore.fixture.nested.mixin;

import oas.dreyka.oascore.fixture.api.FixtureApi;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Marks the greeting, so the log shows that the mixins of the test mod carrying OasCore are applied. */
@Mixin(FixtureApi.class)
abstract class FixtureNestedMixin {
    @Inject(method = "greet", at = @At("RETURN"), cancellable = true)
    private static void oascoreFixture$markNestedGreeting(String caller, CallbackInfoReturnable<String> result) {
        result.setReturnValue(result.getReturnValue() + " through the nested fixture mixin");
    }
}
