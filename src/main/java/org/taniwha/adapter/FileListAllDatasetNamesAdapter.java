package org.taniwha.adapter;

import java.util.List;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.taniwha.port.ListAllDatasetNamesPort;
import org.taniwha.security.AllowedExtensions;
import org.taniwha.util.FileLister;

/**
 * FileListAllDatasetNamesAdapter is an adapter that lists all dataset names from a specified folder.
 * It uses a FileLister to retrieve the list of all files in the datasets folder.
 */
@Component
@Qualifier("simple")
public class FileListAllDatasetNamesAdapter implements ListAllDatasetNamesPort {
	
	/**
	 * The file lister used to list files in the datasets folder.
	 */
	private final FileLister lister;
	
	/**
	 * The path to the datasets folder.
	 */
	private final String datasetsFolder;
	
	/**
	 * Constructs a new FileListAllDatasetNamesAdapter with the specified FileLister and base path.
	 *
	 * @param lister the FileLister to use for listing files
	 * @param basePath the base path where the datasets folder is located
	 */
	public FileListAllDatasetNamesAdapter(FileLister lister, @Value("${app.path}") String basePath) {
		this.lister = lister;
		this.datasetsFolder = basePath + "/datasets";
	}
	
	/**
	 * {@inheritDoc}
	 * <p>This implementation lists all files in the datasets folder with allowed extensions.</p>
	 */
	@Override
	public List<String> list() {
		return lister.listFiles(datasetsFolder, AllowedExtensions.getExtensions());
	}

}
