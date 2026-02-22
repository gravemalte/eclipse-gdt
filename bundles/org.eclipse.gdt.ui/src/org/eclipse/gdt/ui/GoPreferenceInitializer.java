package org.eclipse.gdt.ui;

import org.eclipse.core.runtime.preferences.AbstractPreferenceInitializer;
import org.eclipse.core.runtime.preferences.DefaultScope;
import org.eclipse.core.runtime.preferences.IEclipsePreferences;
import org.eclipse.gdt.lsp.GoplsPreferences;

/**
 * Registers default preference values.
 *
 * Eclipse's "Restore Defaults" button in preference pages only works correctly
 * when defaults are registered in the DefaultScope — setting them anywhere else
 * (e.g. hardcoding in the page) causes the button to clear the value instead of
 * restoring it.
 *
 * Declared via org.eclipse.core.runtime.preferences extension in plugin.xml.
 */
public class GoPreferenceInitializer extends AbstractPreferenceInitializer {

	@Override
	public void initializeDefaultPreferences() {
		IEclipsePreferences defaults = DefaultScope.INSTANCE.getNode(GoplsPreferences.QUALIFIER);
		defaults.put(GoplsPreferences.PREF_GOPLS_PATH, GoplsPreferences.DEFAULT_GOPLS_PATH);

		IEclipsePreferences node = DefaultScope.INSTANCE.getNode("org.eclipse.lsp4e");
		node.putBoolean("saveActions.format", true);
		node.putBoolean("saveActions.organizeImports", true);

		try {
			node.flush();
		} catch (Exception e) {
		}
	}

}
