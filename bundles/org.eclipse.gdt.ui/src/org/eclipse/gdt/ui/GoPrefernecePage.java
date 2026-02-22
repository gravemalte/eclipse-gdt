package org.eclipse.gdt.ui;

import org.eclipse.core.runtime.preferences.InstanceScope;
import org.eclipse.gdt.lsp.GoplsPreferences;
import org.eclipse.jface.preference.FieldEditorPreferencePage;
import org.eclipse.jface.preference.FileFieldEditor;
import org.eclipse.ui.IWorkbench;
import org.eclipse.ui.IWorkbenchPreferencePage;

public class GoPrefernecePage extends FieldEditorPreferencePage implements IWorkbenchPreferencePage {

	public GoPrefernecePage() {
		super(GRID);
		setDescription(getDescription());
	}

	@Override
	protected void createFieldEditors() {
		addField(new FileFieldEditor(GoplsPreferences.PREF_GOPLS_PATH, "gopls binary:", true, getFieldEditorParent()));
	}

	@Override
	public void init(IWorkbench workbench) {
		setPreferenceStore(new org.eclipse.ui.preferences.ScopedPreferenceStore(InstanceScope.INSTANCE,
				GoplsPreferences.QUALIFIER));
	}

	@Override
	public String getDescription() {
		return "Configure the Go development tools.";
	}

}
