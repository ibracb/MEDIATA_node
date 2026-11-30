package org.taniwha.util;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.taniwha.security.FileFilter;

/**
 * FileLister is a utility class that lists files in a specified folder path.
 * It uses a FileFilter to validate the files before including them in the list.
 */
@Component
public class FileLister {
	
	/**
	 * Logger for logging file listing operations and errors.
	 */
	private static final Logger logger = LoggerFactory.getLogger(FileLister.class);
	
	/**
	 * FileFilter used to validate files before listing them.
	 */
	private final FileFilter fileFilter;
	
	/**
	 * Constructs a FileLister with the specified FileFilter.
	 *
	 * @param fileFilter the FileFilter to use for validating files
	 */
	public FileLister(FileFilter fileFilter) {
		this.fileFilter = fileFilter;
	}
	
	/**
	 * Lists the files in the specified folder path.
	 * Only regular files that pass the validation of the FileFilter are included in the list.
	 *
	 * @param folderPath the path of the folder to list files from
	 * @param extensions optional file extensions to filter the files
	 * @return a list of file names in the specified folder
	 */
	public List<String> listFiles(String folderPath, String... extensions) {
		try {
            Path dir = Paths.get(folderPath).normalize();
            if (!Files.exists(dir)) {
                return new ArrayList<>();
            }
            try (var files = Files.list(dir)) {
                return files
                        .filter(Files::isRegularFile)
                        .filter(p -> {
                            try {
                                fileFilter.validate(p);
                                return true;
                            } catch (Exception e) {
                                logger.debug("File validation failed for {}: {}", p, e.getMessage());
                                return false;
                            }
                        })
                        .filter(extensions != null && extensions.length > 0 ? p -> {
                            String fileName = p.getFileName().toString().toLowerCase();
                            for (String ext : extensions) {
                                if (fileName.endsWith(ext.toLowerCase())) {
                                    return true;
                                }
                            }
                            return false;
                        } : p -> true)
                        .map(path -> path.getFileName().toString())
                        .toList();
            }
        } catch (IOException e) {
            logger.error("Failed to list files in folder: {}", folderPath, e);
            return new ArrayList<>();
        }
	}

}
