package org.eclipse.gdt.ui.wizard;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

import org.eclipse.core.resources.IContainer;
import org.eclipse.core.resources.IFile;
import org.eclipse.core.resources.ResourcesPlugin;
import org.eclipse.core.runtime.CoreException;
import org.eclipse.core.runtime.Path;
import org.eclipse.jface.viewers.IStructuredSelection;
import org.eclipse.jface.wizard.Wizard;
import org.eclipse.ui.INewWizard;
import org.eclipse.ui.IWorkbench;
import org.eclipse.ui.IWorkbenchPage;
import org.eclipse.ui.PartInitException;
import org.eclipse.ui.PlatformUI;
import org.eclipse.ui.part.FileEditorInput;

/**
 * New Go source file wizard.
 *
 * Accessible via File → New → Other → Go → Go File, or via right-click → New →
 * Go File on a Go project.
 *
 * Creates a .go file with a package declaration and opens it in the editor.
 */
public class GoNewFileWizard extends Wizard implements INewWizard {

	private IStructuredSelection selection;
	private GoNewFileWizardPage page;

	public GoNewFileWizard() {
		setWindowTitle("New Go File");
		setNeedsProgressMonitor(false);
	}

	@Override
	public void init(IWorkbench workbench, IStructuredSelection selection) {
		this.selection = selection;
	}

	@Override
	public void addPages() {
		page = new GoNewFileWizardPage(selection);
		addPage(page);
	}

	@Override
	public boolean performFinish() {
		String containerPath = page.getContainerPath();
		String fileName = page.getFileName();
		String packageName = page.getPackageName();

		try {
			IContainer container = (IContainer) ResourcesPlugin.getWorkspace().getRoot().findMember(containerPath);
			IFile file = container.getFile(new Path(fileName));

			// Create the file with a package declaration
			String content = buildFileContent(packageName, fileName);
			InputStream stream = new ByteArrayInputStream(content.getBytes(StandardCharsets.UTF_8));
			file.create(stream, true, null);

			// Open the new file in the editor
			openInEditor(file);

			return true;

		} catch (CoreException e) {
			setErrorMessage("Failed to create file: " + e.getMessage());
			return false;
		}
	}

	/**
	 * Builds the initial file content. "main" package gets a main() function stub,
	 * others just get the declaration.
	 */
	private String buildFileContent(String packageName, String fileName) {
		StringBuilder sb = new StringBuilder();
		sb.append("package ").append(packageName).append("\n");

		if ("main".equals(packageName)) {
			sb.append("\n");
			sb.append("func main() {\n");
			sb.append("\t\n");
			sb.append("}\n");
		}

		return sb.toString();
	}

	private void openInEditor(IFile file) {
		IWorkbenchPage activePage = PlatformUI.getWorkbench().getActiveWorkbenchWindow().getActivePage();
		if (activePage == null) {
			return;
		}
		try {
			activePage.openEditor(new FileEditorInput(file), "org.goeclipse.ui.goEditor");
		} catch (PartInitException e) {
		}
	}

	private void setErrorMessage(String message) {
		if (page != null) {
			page.setErrorMessage(message);
		}
	}
}
