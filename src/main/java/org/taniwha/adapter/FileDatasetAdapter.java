package org.taniwha.adapter;

import java.util.List;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.taniwha.port.DatasetPort;
import org.taniwha.security.AllowedExtensions;
import org.taniwha.util.FileLister;

/**
 * Output adapter for managing datasets stored in the file system.
 */
@Component
@Qualifier("simple")
public class FileDatasetAdapter implements DatasetPort {
	
	/**
	 * The file lister used to list files in the datasets folder.
	 */
	private final FileLister lister;
	
	/**
	 * The path to the datasets folder.
	 */
	private final String datasetsFolder;
	
	/**
	 * Constructs a new FileDatasetAdapter with the specified FileLister and base path.
	 *
	 * @param lister the FileLister to use for listing files
	 * @param basePath the base path where the datasets folder is located
	 */
	public FileDatasetAdapter(FileLister lister, @Value("${app.path}") String basePath) {
		this.lister = lister;
		this.datasetsFolder = basePath + "/datasets";
	}
	
	/**
	 * {@inheritDoc}
	 * <p>This implementation lists all files in the datasets folder with allowed extensions.</p>
	 */
	@Override
	public List<String> listAllNames() {
		return lister.listFiles(datasetsFolder, AllowedExtensions.getExtensions());
	}

}
