package oas.dreyka.oascore.boot;

import net.fabricmc.loader.api.LanguageAdapter;
import net.fabricmc.loader.api.LanguageAdapterException;
import net.fabricmc.loader.api.ModContainer;

public final class GatedLanguageAdapter implements LanguageAdapter {
    @Override
    public <T> T create(ModContainer mod, String value, Class<T> type) throws LanguageAdapterException {
        if (InstallCheck.report().hasProblems()) {
            return InertEntrypoint.of(type);
        }
        return LanguageAdapter.getDefault().create(mod, value, type);
    }
}
