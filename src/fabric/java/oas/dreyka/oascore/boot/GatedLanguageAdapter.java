package oas.dreyka.oascore.boot;

import net.fabricmc.loader.api.LanguageAdapter;
import net.fabricmc.loader.api.LanguageAdapterException;
import net.fabricmc.loader.api.ModContainer;

/** Starts the mods that need OasCore, or none of their code when the install has problems. */
public final class GatedLanguageAdapter implements LanguageAdapter {
    @Override
    public <T> T create(ModContainer mod, String value, Class<T> type) throws LanguageAdapterException {
        if (InstallCheck.report().hasProblems()) {
            return InertEntrypoint.of(type);
        }
        return LanguageAdapter.getDefault().create(mod, value, type);
    }
}
