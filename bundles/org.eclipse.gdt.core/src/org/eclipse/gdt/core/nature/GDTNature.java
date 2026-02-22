package org.eclipse.gdt.core.nature;

import org.eclipse.core.resources.ICommand;
import org.eclipse.core.resources.IProject;
import org.eclipse.core.resources.IProjectDescription;
import org.eclipse.core.resources.IProjectNature;
import org.eclipse.core.runtime.CoreException;
import org.eclipse.gdt.core.GDTConstants;

/**
 * The Go Development Tools (GDT) project nature.
 *
 * Configuring a project with this nature marks it as a GDT project and
 * automatically installs/removes the {@link GoBuilder} in the project's build
 * spec.
 *
 * The nature ID is {@value GDTConstants#NATURE_ID}.
 */
public class GDTNature implements IProjectNature {

	private IProject project;

	@Override
	public void configure() throws CoreException {
		IProjectDescription desc = project.getDescription();
		ICommand[] commands = desc.getBuildSpec();

		for (ICommand command : commands) {
			if (command.getBuilderName().equals(GDTConstants.BUILDER_ID)) {
				return; // builder already installed
			}
		}

		ICommand[] newCommands = new ICommand[commands.length + 1];
		System.arraycopy(commands, 0, newCommands, 0, commands.length);

		ICommand goCommand = desc.newCommand();
		goCommand.setBuilderName(GDTConstants.BUILDER_ID);
		newCommands[commands.length] = goCommand;

		desc.setBuildSpec(newCommands);
		project.setDescription(desc, null);

	}

	@Override
	public void deconfigure() throws CoreException {
		IProjectDescription desc = project.getDescription();
		ICommand[] commands = desc.getBuildSpec();

		for (int i = 0; i < commands.length; i++) {
			if (commands[i].getBuilderName().equals(GDTConstants.BUILDER_ID)) {
				ICommand[] newCommands = new ICommand[commands.length - 1];
				System.arraycopy(commands, 0, newCommands, 0, i);
				System.arraycopy(commands, i + 1, newCommands, i, commands.length - i - 1);
				desc.setBuildSpec(newCommands);
				project.setDescription(desc, null);
				return;
			}
		}
	}

	public static void addGDTNature(IProject project) throws CoreException {
		if (hasGoNature(project)) {
			return;
		}
		IProjectDescription desc = project.getDescription();
		String[] natures = desc.getNatureIds();
		String[] newNatures = new String[natures.length + 1];
		System.arraycopy(natures, 0, newNatures, 0, natures.length);
		newNatures[natures.length] = GDTConstants.NATURE_ID;
		desc.setNatureIds(newNatures);
		project.setDescription(desc, null);
	}

	@Override
	public IProject getProject() {
		return this.project;
	}

	@Override
	public void setProject(IProject project) {
		this.project = project;
	}

	public static boolean hasGoNature(IProject project) {
		try {
			return project != null && project.isAccessible() && project.hasNature(GDTConstants.NATURE_ID);

		} catch (CoreException e) {
			return false;
		}
	}

}
