package org.eclipse.gdt.lsp.gopls;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.URI;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.eclipse.core.runtime.Platform;
import org.eclipse.gdt.lsp.GoplsPreferences;
import org.eclipse.lsp4e.server.ProcessStreamConnectionProvider;

public class GoplsStreamConnectionProvider extends ProcessStreamConnectionProvider {

	private Process process;
	private InputStream inputStream;
	private OutputStream outputStream;

	@Override
	public void start() throws IOException {
		String goplsPath = GoplsPreferences.getGoplsPath();

		Platform.getLog(GoplsStreamConnectionProvider.class)
				.info("GoEclipse: launching gopls from path: '" + goplsPath + "'");

		Path path = Paths.get(goplsPath);
		if (path.isAbsolute()) {
			if (!Files.exists(path)) {
				throw new IOException("gopls not found at: '" + goplsPath + "'. "
						+ "Please update the path in Window > Preferences > Go.");
			}
			if (!Files.isExecutable(path)) {
				throw new IOException("gopls is not executable: '" + goplsPath + "'.");
			}
		}

		ProcessBuilder builder = new ProcessBuilder(List.of(goplsPath)).redirectErrorStream(false);

		String workingDir = System.getProperty("user.home");
		builder.directory(new File(workingDir));

		Platform.getLog(GoplsStreamConnectionProvider.class).info("GoEclipse: working directory: '" + workingDir + "'");

		process = builder.start();

		inputStream = process.getInputStream();
		outputStream = process.getOutputStream();

		Platform.getLog(GoplsStreamConnectionProvider.class).info("GoEclipse: gopls started, PID " + process.pid());
	}

	@Override
	public InputStream getInputStream() {
		return inputStream;
	}

	@Override
	public OutputStream getOutputStream() {
		return outputStream;
	}

	@Override
	public InputStream getErrorStream() {
		return process != null ? process.getErrorStream() : null;
	}

	@Override
	public void stop() {
		Platform.getLog(GoplsStreamConnectionProvider.class).info("GoEclipse: stopping gopls");
		if (process != null && process.isAlive()) {
			process.destroy();
		}
		process = null;
		inputStream = null;
		outputStream = null;
	}

	@Override
	public Object getInitializationOptions(URI rootUri) {
		Map<String, Object> options = new HashMap<>();
		Map<String, Object> goplsSettings = new HashMap<>();

		goplsSettings.put("semanticTokens", true);
		return options;
	}

}
