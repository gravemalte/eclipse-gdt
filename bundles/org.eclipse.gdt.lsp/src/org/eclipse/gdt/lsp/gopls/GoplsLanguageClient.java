package org.eclipse.gdt.lsp.gopls;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import org.eclipse.lsp4e.client.DefaultLanguageClient;
import org.eclipse.lsp4j.ProgressParams;
import org.eclipse.lsp4j.WorkDoneProgressBegin;
import org.eclipse.lsp4j.WorkDoneProgressEnd;
import org.eclipse.lsp4j.WorkDoneProgressNotification;
import org.eclipse.lsp4j.jsonrpc.messages.Either;

/**
 * Custom language client for gopls.
 *
 * Problem: gopls never sends a WorkDoneProgressEnd for the "Setting up
 * workspace" progress token — it intentionally keeps it open as a persistent
 * background task. LSP4E therefore spins a progress monitor forever.
 *
 * Additionally, orphaned End notifications arrive from previous gopls sessions
 * for tokens LSP4E has no record of.
 *
 * Fix: - Drop all notifications for unknown tokens (orphaned Ends from previous
 * sessions) - When a Begin with title "Setting up workspace" arrives,
 * immediately synthesize an End so LSP4E closes the monitor. All other progress
 * tokens pass through normally so legitimate progress (e.g. code actions,
 * indexing) still shows.
 */
public class GoplsLanguageClient extends DefaultLanguageClient {

	private static final String WORKSPACE_LOADING_TITLE = "Setting up workspace";
	private final Set<Object> suppressedTokens = ConcurrentHashMap.newKeySet();

	@Override
	public void notifyProgress(ProgressParams params) {
		if (!params.getValue().isLeft()) {
			super.notifyProgress(params);
			return;
		}

		Object token = params.getToken().map(l -> l, r -> r);
		WorkDoneProgressNotification notification = params.getValue().getLeft();

		if (notification instanceof WorkDoneProgressBegin begin && WORKSPACE_LOADING_TITLE.equals(begin.getTitle())) {
			suppressedTokens.add(token);
			super.notifyProgress(params);
			synthesizeEnd(params.getToken());
			return;
		}

		if (notification instanceof WorkDoneProgressEnd && suppressedTokens.remove(token)) {
			return;
		}

		super.notifyProgress(params);
	}

	private void synthesizeEnd(Either<String, Integer> token) {
		ProgressParams done = new ProgressParams();
		done.setToken(token);
		WorkDoneProgressEnd end = new WorkDoneProgressEnd();
		end.setMessage("");
		done.setValue(Either.forLeft(end));
		super.notifyProgress(done);
	}

	@Override
	public void dispose() {
		super.dispose();
	}
}
