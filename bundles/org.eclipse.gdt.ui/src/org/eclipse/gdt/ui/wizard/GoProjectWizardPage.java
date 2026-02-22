package org.eclipse.gdt.ui.wizard;

import org.eclipse.core.resources.ResourcesPlugin;
import org.eclipse.jface.wizard.WizardPage;
import org.eclipse.swt.SWT;
import org.eclipse.swt.layout.GridData;
import org.eclipse.swt.layout.GridLayout;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Label;
import org.eclipse.swt.widgets.Text;

/**
 * Single page for the New Go Project wizard.
 */
public class GoProjectWizardPage extends WizardPage {

	private Text projectNameText;
	private Text moduleNameText;

	public GoProjectWizardPage() {
		super("goProjectPage");
		setTitle("Go Project");
		setDescription("Create a new Go project.");
	}

	@Override
	public void createControl(Composite parent) {
		Composite container = new Composite(parent, SWT.NONE);
		container.setLayout(new GridLayout(2, false));

		// Project name
		new Label(container, SWT.NONE).setText("Project name:");
		projectNameText = new Text(container, SWT.BORDER);
		projectNameText.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
		projectNameText.addModifyListener(e -> {
			validate();
		});

		// Module name
		new Label(container, SWT.NONE).setText("Module name:");
		moduleNameText = new Text(container, SWT.BORDER);
		moduleNameText.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
		moduleNameText.setMessage("e.g. github.com/user/myproject");
		moduleNameText.addModifyListener(e -> {
			// Don't auto-sync back — module name is independent
			validate();
		});

		setControl(container);
		setPageComplete(false);
	}

	public String getProjectName() {
		return projectNameText.getText().trim();
	}

	public String getModuleName() {
		return moduleNameText.getText().trim();
	}

	// -------------------------------------------------------------------------

	private void validate() {
		String projectName = getProjectName();
		String moduleName = getModuleName();

		// Project name validation
		if (projectName.isEmpty()) {
			setErrorMessage(null);
			setMessage("Enter a project name.");
			setPageComplete(false);
			return;
		}

		if (ResourcesPlugin.getWorkspace().getRoot().getProject(projectName).exists()) {
			setErrorMessage("A project with this name already exists.");
			setPageComplete(false);
			return;
		}

		if (projectName.contains(" ")) {
			setErrorMessage("Project name must not contain spaces.");
			setPageComplete(false);
			return;
		}

		// Module name validation
		if (moduleName.isEmpty()) {
			setErrorMessage(null);
			setMessage("Enter a module name (used for 'go mod init').");
			setPageComplete(false);
			return;
		}

		if (moduleName.contains(" ")) {
			setErrorMessage("Module name must not contain spaces.");
			setPageComplete(false);
			return;
		}

		setErrorMessage(null);
		setMessage(null);
		setPageComplete(true);
	}
}