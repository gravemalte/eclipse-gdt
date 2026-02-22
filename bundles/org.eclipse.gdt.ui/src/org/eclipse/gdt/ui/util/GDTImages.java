package org.eclipse.gdt.ui.util;

import org.eclipse.gdt.core.GDTConstants;
import org.eclipse.gdt.ui.Activator;
import org.eclipse.jface.resource.ImageDescriptor;
import org.eclipse.jface.resource.JFaceResources;
import org.eclipse.jface.resource.LocalResourceManager;
import org.eclipse.jface.resource.ResourceManager;
import org.eclipse.swt.graphics.Image;
import org.eclipse.ui.ISharedImages;
import org.eclipse.ui.PlatformUI;
import org.eclipse.ui.plugin.AbstractUIPlugin;

public final class GDTImages {

	private static ResourceManager resourceManager;

	public static Image getGoFileImage() {
		ImageDescriptor descriptor = AbstractUIPlugin.imageDescriptorFromPlugin(Activator.PLUGIN_ID,
				GDTConstants.ICON_GO_FILE);
		if (descriptor == null) {
			return PlatformUI.getWorkbench().getSharedImages().getImage(ISharedImages.IMG_OBJ_FILE);
		}
		return getResourceManager().create(descriptor);
	}

	/**
	 * Must be called from your plugin Activator.stop() to prevent image leaks.
	 */
	public static void dispose() {
		if (resourceManager != null) {
			resourceManager.dispose();
			resourceManager = null;
		}
	}

	private static ResourceManager getResourceManager() {
		if (resourceManager == null) {
			resourceManager = new LocalResourceManager(JFaceResources.getResources());
		}
		return resourceManager;
	}

	private GDTImages() {
	}

}
