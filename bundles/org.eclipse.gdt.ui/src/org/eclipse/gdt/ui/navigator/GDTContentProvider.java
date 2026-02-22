package org.eclipse.gdt.ui.navigator;

import org.eclipse.jface.viewers.ITreeContentProvider;

public class GDTContentProvider implements ITreeContentProvider {

	private static final Object[] EMPTY = new Object[0];

	@Override
	public Object[] getElements(Object input) {
		return EMPTY;
	}

	@Override
	public Object[] getChildren(Object parent) {
		return EMPTY;
	}

	@Override
	public Object getParent(Object element) {
		return null;
	}

	@Override
	public boolean hasChildren(Object element) {
		return false;
	}

}
