package org.taniwha.selector;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.taniwha.model.FileCategory;

/**
 * DirectorySelector is a utility class that provides paths to various dataset-related directories based on a base path.
 * It maps different file categories to their corresponding directory paths.
 */
@Component
public class DirectorySelector {
	
	/**
	 * The path to the datasets directory.
	 */
	private final Path datasetsDir;
    
	/**
	 * The path to the mapped datasets directory.
	 */
	private final Path mappedDatasetsDir;
    
	/**
	 * The path to the FHIR mappings directory.
	 */
    private final Path fhirMappingsDir;
    
    /**
	 * The path to the dataset elements directory.
	 */
    private final Path elementsDir;
    
    /**
     * The path to the dataset metadata directory.
     */
    private final Path metadataDir;
    
    /**
	 * A map that associates each FileCategory with its corresponding directory path.
	 */
    private final Map<FileCategory, Path> categoryToPathMap;
    
    /**
	 * Constructs a new DirectorySelector with the specified base path.
	 * It initializes the directory paths for different file categories based on the base path.
	 * It also initializes a map that associates each FileCategory with its corresponding directory path.
	 *
	 * @param basePath the base path where the dataset-related directories are located
	 */
    public DirectorySelector(@Value("${app.path}") String basePath) {
    	Path base = Paths.get(basePath).normalize();
    	this.datasetsDir = base.resolve("datasets").normalize();
    	this.mappedDatasetsDir = datasetsDir;
        this.fhirMappingsDir = base.resolve("fhir_mappings").normalize();
        this.elementsDir = base.resolve("dataset_elements").normalize();
        this.metadataDir = base.resolve("dataset_metadata").normalize();
        categoryToPathMap = Map.of(
			FileCategory.DATASETS, datasetsDir,
			FileCategory.MAPPED_DATASETS, mappedDatasetsDir,
			FileCategory.FHIR_MAPPINGS, fhirMappingsDir,
			FileCategory.DATASET_ELEMENTS, elementsDir,
			FileCategory.DATASET_METADATA, metadataDir
		);
	}
	
    /**
	 * Selects the directory path corresponding to the specified FileCategory.
	 *
	 * @param category the FileCategory for which to select the directory path
	 * @return the Path corresponding to the specified FileCategory
	 */
	public Path selectDirectory(FileCategory category) {
		ensureCategoryIsValid(category);
		return categoryToPathMap.get(category);
	}
	
	/**
	 * Ensures that the specified FileCategory is valid and exists in the categoryToPathMap.
	 * Throws an IllegalArgumentException if the category is null or unknown.
	 *
	 * @param category the FileCategory to validate
	 */
	private void ensureCategoryIsValid(FileCategory category) {
		if (category == null) {
			throw new IllegalArgumentException("FileCategory cannot be null");
		}
		if (!categoryToPathMap.containsKey(category)) {
			throw new IllegalArgumentException("Unknown FileCategory: " + category);
		}
	}

}
