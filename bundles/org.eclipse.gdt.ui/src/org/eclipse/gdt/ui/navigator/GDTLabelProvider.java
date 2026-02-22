package org.eclipse.gdt.ui.navigator;

import org.eclipse.gdt.ui.util.GDTImages;
import org.eclipse.jface.viewers.LabelProvider;
import org.eclipse.swt.graphics.Image;

public class GDTLabelProvider extends LabelProvider {

	@Override
	public Image getImage(Object element) {
		return GDTImages.getGoFileImage();
	}

	@Override
	public String getText(Object element) {
		return null;
	}

}
