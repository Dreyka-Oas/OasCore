package oas.dreyka.oascore.boot;

import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;

public class GatedMixinPlugin implements IMixinConfigPlugin {
    @Override
    public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
        return !InstallCheck.report().hasProblems();
    }
}
