package org.eclipse.gdt.ui.editor;

import java.util.Collections;
import java.util.List;
import java.util.concurrent.TimeUnit;

import org.eclipse.core.runtime.IProgressMonitor;
import org.eclipse.core.runtime.Platform;
import org.eclipse.gdt.ui.util.GDTImages;
import org.eclipse.jface.text.IDocument;
import org.eclipse.lsp4e.LSPEclipseUtils;
import org.eclipse.lsp4e.LanguageServers;
import org.eclipse.lsp4j.DocumentFormattingParams;
import org.eclipse.lsp4j.FormattingOptions;
import org.eclipse.lsp4j.TextDocumentIdentifier;
import org.eclipse.lsp4j.TextEdit;
import org.eclipse.swt.graphics.Image;
import org.eclipse.ui.internal.genericeditor.ExtensionBasedTextEditor;

@SuppressWarnings("restriction")
public class GoEditor extends ExtensionBasedTextEditor {

	@Override
	public Image getTitleImage() {
		return GDTImages.getGoFileImage();
	}

	@Override
	protected void performSave(boolean overwrite, IProgressMonitor progressMonitor) {
		IDocument document = getDocumentProvider().getDocument(getEditorInput());
		String uri = LSPEclipseUtils.toUri(getEditorInput()).toString();

		DocumentFormattingParams params = new DocumentFormattingParams(new TextDocumentIdentifier(uri),
				new FormattingOptions(2, true));

		try {
			List<? extends TextEdit> edits = LanguageServers.forDocument(document)
					.withFilter(caps -> caps.getDocumentFormattingProvider() != null)
					.computeFirst(ls -> ls.getTextDocumentService().formatting(params)).get(3, TimeUnit.SECONDS)
					.orElse(Collections.emptyList());

			for (TextEdit edit : edits) {
				int start = LSPEclipseUtils.toOffset(edit.getRange().getStart(), document);
				int end = LSPEclipseUtils.toOffset(edit.getRange().getEnd(), document);
				document.replace(start, end - start, edit.getNewText());
			}
		} catch (Exception e) {
			Platform.getLog(GoEditor.class).warn("GoEclipse: format on save failed", e);
		}

		super.performSave(overwrite, progressMonitor);
	}

	@Override
	public void dispose() {
		super.dispose();
	}
}
