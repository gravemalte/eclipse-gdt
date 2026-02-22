package org.eclipse.gdt.ui.wizard;

import org.eclipse.core.resources.IContainer;
import org.eclipse.core.resources.IResource;
import org.eclipse.core.resources.ResourcesPlugin;
import org.eclipse.jface.viewers.IStructuredSelection;
import org.eclipse.jface.wizard.WizardPage;
import org.eclipse.swt.SWT;
import org.eclipse.swt.layout.GridData;
import org.eclipse.swt.layout.GridLayout;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Label;
import org.eclipse.swt.widgets.Text;

public class GoNewFileWizardPage extends WizardPage {

	private final IStructuredSelection selection;

	private Text containerText;
	private Text fileNameText;
	private Text packageNameText;

	public GoNewFileWizardPage(IStructuredSelection selection) {
		super("goNewFilePage");
		setTitle("Go Source File");
		setDescription("Create a new Go source file.");
		this.selection = selection;
	}

	@Override
	public void createControl(Composite parent) {
		Composite container = new Composite(parent, SWT.NONE);
		container.setLayout(new GridLayout(2, false));

		new Label(container, SWT.NONE).setText("Location:");
		containerText = new Text(container, SWT.BORDER);
		containerText.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
		containerText.addModifyListener(e -> validate());

		new Label(container, SWT.NONE).setText("File name:");
		fileNameText = new Text(container, SWT.BORDER);
		fileNameText.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
		fileNameText.setMessage("e.g. myfile.go (.go is optional)");
		fileNameText.addModifyListener(e -> {
			validate();
		});

		new Label(container, SWT.NONE).setText("Package name:");
		packageNameText = new Text(container, SWT.BORDER);
		packageNameText.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
		packageNameText.setMessage("e.g. example");
		packageNameText.addModifyListener(e -> validate());

		// Pre-fill container from current selection
		if (selection != null && !selection.isEmpty()) {
			Object first = selection.getFirstElement();
			if (first instanceof IResource resource) {
				IContainer container2 = resource instanceof IContainer c ? c : resource.getParent();
				containerText.setText(container2.getFullPath().toString());
			}
		}

		setControl(container);
		validate();

	}

	public String getContainerPath() {
		return containerText.getText().trim();
	}

	public String getFileName() {
		String name = fileNameText.getText().trim();
		// Auto-append .go if missing
		if (!name.isEmpty() && !name.endsWith(".go")) {
			name += ".go";
		}
		return name;
	}

	public String getPackageName() {
		return packageNameText.getText().trim();
	}

	private void validate() {
		String containerPath = getContainerPath();
		String fileName = getFileName();
		String packageName = getPackageName();

		if (containerPath.isEmpty()) {
			setErrorMessage(null);
			setMessage("Select a project or folder.");
			setPageComplete(false);
			return;
		}

		IResource resource = ResourcesPlugin.getWorkspace().getRoot().findMember(containerPath);
		if (resource == null || !resource.exists() || !(resource instanceof IContainer)) {
			setErrorMessage("Location does not exist.");
			setPageComplete(false);
			return;
		}

		if (fileName.isEmpty()) {
			setErrorMessage(null);
			setMessage("Enter a file name.");
			setPageComplete(false);
			return;
		}

		if (((IContainer) resource).getFile(new org.eclipse.core.runtime.Path(fileName)).exists()) {
			setErrorMessage("A file with this name already exists.");
			setPageComplete(false);
			return;
		}

		if (packageName.isEmpty()) {
			setErrorMessage(null);
			setMessage("Enter a package name.");
			setPageComplete(false);
			return;
		}

		if (packageName.contains(" ")) {
			setErrorMessage("Package name must not contain spaces.");
			setPageComplete(false);
			return;
		}

		setErrorMessage(null);
		setMessage(null);
		setPageComplete(true);
	}

}
