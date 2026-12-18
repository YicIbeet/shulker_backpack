package org.ibeet.shulkerbackpack;

/**
 * Single source of truth for the version string.
 *
 * <p>Must match {@code gradle.properties} {@code mod_version} and {@code release.json}
 * when a release is produced.</p>
 */
public final class ShulkerBackpackMetadata {

    public static final String MOD_VERSION = "1.0.0";

    private ShulkerBackpackMetadata() {
    }
}
