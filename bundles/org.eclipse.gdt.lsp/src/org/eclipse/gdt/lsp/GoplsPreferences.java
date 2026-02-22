package org.eclipse.gdt.lsp;

import org.eclipse.core.runtime.Platform;
import org.eclipse.core.runtime.preferences.IPreferencesService;
import org.eclipse.core.runtime.preferences.InstanceScope;
import org.osgi.service.prefs.BackingStoreException;
import org.osgi.service.prefs.Preferences;

/**
 * Central access point for GoEclipse LSP preferences.
 *
 * Preferences are stored in the Eclipse instance scope (workspace-level),
 * meaning each workspace can have its own gopls binary path.
 */
public class GoplsPreferences {

	/** The preference node qualifier - matches the bundle symbolic name. */
	public static final String QUALIFIER = "org.eclipse.gdt.lsp";

	/** Preference key for the absolute path to the gopls binary. */
	public static final String PREF_GOPLS_PATH = "gopls.path";

	/** Default: try to find gopls on the system PATH. */
	public static final String DEFAULT_GOPLS_PATH = "gopls";

	private GoplsPreferences() {
	}

	/**
	 * Returns the configured gopls binary path. Falls back to
	 * {@value #DEFAULT_GOPLS_PATH} if not set, which works when gopls is on the
	 * system PATH.
	 */
	public static String getGoplsPath() {
		IPreferencesService service = Platform.getPreferencesService();
		return service.getString(QUALIFIER, PREF_GOPLS_PATH, DEFAULT_GOPLS_PATH, null);
	}

	/**
	 * Persists the gopls binary path to the workspace preferences.
	 */
	public static void setGoplsPath(String path) {
		Preferences prefs = InstanceScope.INSTANCE.getNode(QUALIFIER);
		prefs.put(PREF_GOPLS_PATH, path);
		try {
			prefs.flush();
		} catch (BackingStoreException e) {
			// Log but don't crash - the value is still set in memory
			Platform.getLog(GoplsPreferences.class).error("Failed to persist gopls path preference", e);
		}
	}

}
