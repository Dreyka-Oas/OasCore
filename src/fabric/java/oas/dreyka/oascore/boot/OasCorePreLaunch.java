package oas.dreyka.oascore.boot;

import net.fabricmc.api.EnvType;
import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.api.entrypoint.PreLaunchEntrypoint;
import oas.dreyka.oascore.boot.report.InstallReport;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Stops a server whose install has problems. A client shows them on a screen instead. */
public final class OasCorePreLaunch implements PreLaunchEntrypoint {
    private static final Logger LOGGER = LoggerFactory.getLogger("OasCore");

    @Override
    public void onPreLaunch() {
        InstallReport report = InstallCheck.report();
        if (!report.hasProblems()) {
            return;
        }
        if (FabricLoader.getInstance().getEnvironmentType() == EnvType.SERVER) {
            LaunchReportLog.write(report, LOGGER);
            System.exit(1);
        }
    }
}
