package org.taniwha.repository;

import java.util.List;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Repository;
import org.taniwha.security.AllowedExtensions;
import org.taniwha.util.FileLister;

/**
 * FileListDatasetsRepository is a repository implementation that lists datasets from a specified folder.
 * It uses a FileLister to retrieve the list of files in the datasets folder.
 */
@Repository
@Qualifier("simple")
public class FileListDatasetsRepository implements ListDatasetsRepository {
	
	/**
	 * The file lister used to list files in the datasets folder.
	 */
	private final FileLister lister;
	
	/**
	 * The path to the datasets folder.
	 */
	private final String datasetsFolder;
	
	/**
	 * Constructs a new FileListDatasetsRepository with the specified FileLister and base path.
	 *
	 * @param lister the FileLister to use for listing files
	 * @param basePath the base path where the datasets folder is located
	 */
	public FileListDatasetsRepository(FileLister lister, @Value("${app.path}") String basePath) {
		this.lister = lister;
		this.datasetsFolder = basePath + "/datasets";
	}
	
	/**
	 * {@inheritDoc}
	 * <p>This implementation lists all files in the datasets folder with allowed extensions.</p>
	 */
	@Override
	public List<String> findAll() {
		return lister.listFiles(datasetsFolder, AllowedExtensions.getExtensions());
	}

}
