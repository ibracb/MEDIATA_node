package org.taniwha.adapter;

import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Component;
import org.taniwha.config.FileSystemSourceProperties;
import org.taniwha.config.FileSystemSourceProperties.FileSource;
import org.taniwha.dto.FileInfoDto;
import org.taniwha.model.FileCategory;
import org.taniwha.port.DatasetPort;
import org.taniwha.security.AllowedExtensions;
import org.taniwha.util.FileLister;

/**
 * Output adapter for managing datasets stored in the file system.
 * <p>
 * The connections come from the {@code app.sources.file-system[*]} configuration
 * section: one entry per folder, in configuration order. When the section is
 * absent the adapter keeps listing the default {@code ${app.path}/datasets}
 * folder, so a deployment without the section behaves exactly as before.
 * </p>
 * <p>
 * Namespaces ({@code app.sources.file-system[*].name}) and multiple file connections
 * are not supported yet, because listing is the only operation implemented and
 * route resolution does not strip namespaces. Both are rejected at startup
 * instead of failing later on a request.
 * </p>
 */
@Component
@Qualifier("simple")
public class FileSystemDatasetAdapter implements DatasetPort {
	
	/**
	 * The file lister used to list files in each configured folder.
	 */
	private final FileLister lister;
	
	/**
	 * The folder used when a connection leaves its path blank.
	 */
	private final String defaultDatasetsFolder;
	
	/**
	 * The connections to list, already resolved against the default folder.
	 */
	private final List<FileSource> sources;
	
	/**
	 * Constructs a new FileDatasetAdapter with the specified FileLister, base path
	 * and environment holding the {@code app.sources.file-system[*]} section.
	 *
	 * @param lister the FileLister to use for listing files
	 * @param basePath the base path where the datasets folder is located
	 * @param environment the environment holding the file source configuration
	 * @throws IllegalStateException when a namespace or several file connections
	 *                               are configured but not supported yet
	 */
	public FileSystemDatasetAdapter(FileLister lister, @Value("${app.path}") String basePath, Environment environment) {
		this.lister = lister;
		this.defaultDatasetsFolder = basePath + "/datasets";
		this.sources = resolve(FileSystemSourceProperties.from(environment));
		validate(this.sources);
	}
	
	/**
	 * {@inheritDoc}
	 * <p>This implementation lists the files of every configured folder that pass
	 * file validation, keeping the configuration order.</p>
	 */
	@Override
	public List<String> listAllNames() {
		List<String> names = new ArrayList<>();
		for (FileSource source : sources) {
			names.addAll(lister.listFiles(source.path(), AllowedExtensions.getExtensions()));
		}
		return names;
	}
	
	/**
	 * {@inheritDoc}
	 * <p>This implementation lists the files of every configured folder with their
	 * metadata, keeping the configuration order. It shares the very same scan as
	 * {@link #listAllNames()}, so both listings always describe the same files.</p>
	 * <p>Only {@link FileCategory#DATASETS} is served: this source has no folders for
	 * any other category, so the parameter is accepted for contract conformance and
	 * does not narrow the listing.</p>
	 */
	@Override
	public List<FileInfoDto> listInfos() {
		return lister.listFilesWithInfo(FileCategory.DATASETS);
	}
	
	/**
	 * Resolves the configured connections against the default folder: an absent
	 * section becomes a single default connection and a blank path falls back to
	 * the default folder.
	 *
	 * @param properties the bound configuration
	 * @return the connections to list, never empty
	 */
	private List<FileSource> resolve(FileSystemSourceProperties properties) {
		if (properties.getSources().isEmpty()) {
			return List.of(new FileSource(defaultDatasetsFolder, null));
		}
		List<FileSource> resolved = new ArrayList<>(properties.getSources().size());
		for (FileSource source : properties.getSources()) {
			resolved.add(new FileSource(source.hasPath() ? source.path() : defaultDatasetsFolder, source.name()));
		}
		return List.copyOf(resolved);
	}
	
	/**
	 * Rejects the file source settings that listing cannot honour yet, so a
	 * misconfigured deployment fails at startup rather than on a request.
	 *
	 * @param resolved the connections to validate
	 * @throws IllegalStateException when a namespace or several connections are set
	 */
	private void validate(List<FileSource> resolved) {
		for (FileSource source : resolved) {
			if (source.hasName()) {
				throw new IllegalStateException(
						"File dataset source '" + source.name() + "' declares a namespace, which is not supported"
								+ " yet: dataset route resolution does not strip namespaces");
			}
		}
		if (resolved.size() > 1) {
			throw new IllegalStateException(
					"Multiple file dataset sources are not supported yet: they would collide without a namespace");
		}
	}

}
