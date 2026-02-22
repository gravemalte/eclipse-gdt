package org.eclipse.gdt.ui.wizard;

import org.eclipse.core.resources.IProject;
import org.eclipse.core.resources.IProjectDescription;
import org.eclipse.core.resources.ResourcesPlugin;
import org.eclipse.core.runtime.CoreException;
import org.eclipse.core.runtime.IProgressMonitor;
import org.eclipse.core.runtime.IStatus;
import org.eclipse.core.runtime.Status;
import org.eclipse.core.runtime.jobs.Job;
import org.eclipse.gdt.core.nature.GDTNature;
import org.eclipse.jface.viewers.IStructuredSelection;
import org.eclipse.jface.wizard.Wizard;
import org.eclipse.ui.INewWizard;
import org.eclipse.ui.IWorkbench;

/**
 * New Go Project wizard.
 *
 * Accessible via File → New → Project → Go → Go Project.
 *
 * Creates a new Eclipse project, adds the Go nature, and runs "go mod init
 * <moduleName>" to initialise the Go module.
 */
public class GoProjectWizard extends Wizard implements INewWizard {

	private GoProjectWizardPage page;

	public GoProjectWizard() {
		setWindowTitle("New Go Project");
		setNeedsProgressMonitor(true);
	}

	@Override
	public void init(IWorkbench workbench, IStructuredSelection selection) {
		// nothing to initialise from the workbench selection
	}

	@Override
	public void addPages() {
		page = new GoProjectWizardPage();
		addPage(page);
	}

	@Override
	public boolean performFinish() {
		String projectName = page.getProjectName();
		String moduleName = page.getModuleName();

		Job job = new Job("Creating Go project '" + projectName + "'") {
			@Override
			protected IStatus run(IProgressMonitor monitor) {
				monitor.beginTask("Creating Go project", 3);
				try {
					monitor.subTask("Creating project");
					IProject project = createProject(projectName, monitor);
					monitor.worked(1);

					monitor.subTask("Adding Go nature");
					GDTNature.addGDTNature(project);
					monitor.worked(1);

					monitor.subTask("Initialising Go module");
					runGoModInit(project, moduleName, monitor);
					monitor.worked(1);

					return Status.OK_STATUS;

				} catch (CoreException e) {
					return e.getStatus();
				} catch (Exception e) {
					return Status.error("Failed to create Go project: " + e.getMessage(), e);
				} finally {
					monitor.done();
				}
			}
		};

		job.setUser(true);
		job.schedule();
		return true;
	}

	private IProject createProject(String name, IProgressMonitor monitor) throws CoreException {
		IProject project = ResourcesPlugin.getWorkspace().getRoot().getProject(name);
		if (!project.exists()) {
			IProjectDescription desc = ResourcesPlugin.getWorkspace().newProjectDescription(name);
			project.create(desc, monitor);
		}
		if (!project.isOpen()) {
			project.open(monitor);
		}
		return project;
	}

	private void runGoModInit(IProject project, String moduleName, IProgressMonitor monitor) throws Exception {

		String goPath = findGoBinary();

		ProcessBuilder pb = new ProcessBuilder(goPath, "mod", "init", moduleName)
				.directory(project.getLocation().toFile()).redirectErrorStream(true);

		Process process = pb.start();
		int exitCode = process.waitFor();

		if (exitCode != 0) {
			String output = new String(process.getInputStream().readAllBytes());
			throw new Exception("'go mod init' failed (exit " + exitCode + "):\n" + output);
		}

		// Refresh so Eclipse sees the newly created go.mod
		project.refreshLocal(IProject.DEPTH_INFINITE, monitor);
	}

	/**
	 * Finds the 'go' binary. Tries common locations before falling back to just
	 * "go" and relying on the system PATH.
	 */
	private String findGoBinary() {
		// Common install locations
		String[] candidates = { "/usr/local/go/bin/go", "/usr/lib/go/bin/go",
				System.getProperty("user.home") + "/go/bin/go", "go" // fallback: rely on PATH
		};

		for (String candidate : candidates) {
			if (candidate.equals("go")) {
				return candidate; // always try PATH as last resort
			}
			java.io.File file = new java.io.File(candidate);
			if (file.exists() && file.canExecute()) {
				return candidate;
			}
		}
		return "go";
	}
}
