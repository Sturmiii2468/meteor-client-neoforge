package meteordevelopment.meteorclient.compat;

import java.util.Set;

/** Version policy for the optional Sodium chunk-rendering hooks on MC 1.21.1. */
public final class SodiumCompatibility {
    private static final Set<String> SUPPORTED = Set.of("0.6.13", "0.8.13", "0.8.15");

    private SodiumCompatibility() {}

    public static boolean supports(String version) {
        if (version == null) return false;
        // Accept the ordinary mod version as well as release names containing
        // the Minecraft version and loader. Never accept beta/RC versions implicitly.
        String normalized = version.trim();
        if (normalized.startsWith("mc1.21.1-")) normalized = normalized.substring("mc1.21.1-".length());
        int metadata = normalized.indexOf('+');
        if (metadata >= 0) normalized = normalized.substring(0, metadata);
        if (normalized.endsWith("-neoforge")) normalized = normalized.substring(0, normalized.length() - "-neoforge".length());
        return SUPPORTED.contains(normalized);
    }
}
