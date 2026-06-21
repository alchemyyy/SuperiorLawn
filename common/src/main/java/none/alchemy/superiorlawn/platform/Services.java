package none.alchemy.superiorlawn.platform;

import none.alchemy.superiorlawn.SuperiorLawn;
import none.alchemy.superiorlawn.platform.services.IPlatformHelper;

import java.util.ServiceLoader;

public final class Services {
    public static final IPlatformHelper PLATFORM = load(IPlatformHelper.class);

    private Services() {
    }

    private static <T> T load(Class<T> serviceClass) {
        return ServiceLoader.load(serviceClass)
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("No service implementation found for " + serviceClass.getName() + " in " + SuperiorLawn.MOD_ID));
    }
}
