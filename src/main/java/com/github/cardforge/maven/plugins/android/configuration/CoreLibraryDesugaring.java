package com.github.cardforge.maven.plugins.android.configuration;

// Mirrors the android.desugar.* properties of D8Mojo
public class CoreLibraryDesugaring {
    private Boolean enabled;
    private String artifactId;
    private String version;
    private String r8Version;
    private String keepRules;

    public Boolean isEnabled() {
        return enabled;
    }

    public String getArtifactId() {
        return artifactId;
    }

    public String getVersion() {
        return version;
    }

    public String getR8Version() {
        return r8Version;
    }

    public String getKeepRules() {
        return keepRules;
    }
}
