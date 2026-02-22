package org.eclipse.gdt.core;

public class GDTConstants {

	/** The plugin/bundle ID - must match Bundle-SymbolicName in MANIFEST.MF */
	public static final String PLUGIN_ID = "org.eclipse.gdt.core";

	/** The Go project nature ID - used to identify Go projects in the workspace */
	public static final String NATURE_ID = PLUGIN_ID + ".nature";

	/**
	 * The Go project builder ID - must match the builder declaration in plugin.xml
	 */
	public static final String BUILDER_ID = PLUGIN_ID + ".gdtBuilder";

	/** Marker type for Go-related problem markers (errors, warnings) */
	public static final String MARKER_ID = PLUGIN_ID + ".gdtProblem";

	/** File extension for Go source files */
	public static final String GDT_GO_FILE_EXTENSION = "go";

	/** The go.mod file name - marks the root of a Go module */
	public static final String GDT_GO_MOD_FILE = "go.mod";

	public static final String GDT_GOFMT_ACTION = "org.eclipse.lsp4e.format";

	public static final String ICON_GO_FILE = "icons/go_file.svg";

	private GDTConstants() {
	}

}
