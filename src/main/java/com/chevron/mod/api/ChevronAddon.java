package com.chevron.mod.api;

/**
 * Entry point for a Chevron addon. Load an implementation with {@link java.util.ServiceLoader}
 * by listing it in META-INF/services/com.chevron.mod.api.ChevronAddon.
 */
public interface ChevronAddon {
    /** Called once during Chevron startup. Register worlds, gates, trades, record lines and event listeners here. */
    void register(ChevronApi api);
}
