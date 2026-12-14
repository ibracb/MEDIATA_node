package org.taniwha.util;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.function.Predicate;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.taniwha.dto.FileInfoDto;
import org.taniwha.model.FileCategory;
import org.taniwha.security.FileFilter;
import org.taniwha.selector.DirectorySelector;

/**
 * FileLister is a utility class that lists files in a specified folder path.
 * It uses a FileFilter to validate the files before including them in the list.
 * <p>
 * Every listing goes through the same scan, {@link #listFilesWithInfo(String, String...)}:
 * names and metadata always describe the very same set of files, so the discovery
 * catalog can never show a name whose metadata comes from somewhere else.
 * </p>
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
	 * DirectorySelector used to select directories for listing files.
	 */
	private final DirectorySelector directorySelector;
	
	/**
	 * Constructs a FileLister with the specified FileFilter.
	 *
	 * @param fileFilter the FileFilter to use for validating files
	 * @param directorySelector the DirectorySelector to use for selecting directories
	 */
	public FileLister(FileFilter fileFilter, DirectorySelector directorySelector) {
		this.fileFilter = fileFilter;
		this.directorySelector = directorySelector;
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
		return listFilesWithInfo(folderPath, extensions).stream()
				.map(FileInfoDto::getName)
				.toList();
	}
	
	/**
	 * Lists the files of the folder that holds the specified category, with their metadata.
	 *
	 * @param category the category whose folder is listed
	 * @return the files of that folder, sorted by name, or an empty list
	 */
	public List<FileInfoDto> listFilesWithInfo(FileCategory category) {
		return listFilesWithInfo(directorySelector.selectDirectory(category).toString());
	}
	
	/**
	 * Lists the files of the specified folder with their metadata. This is the single
	 * scan shared by every listing: regular files that pass the FileFilter, optionally
	 * narrowed down to the given extensions, sorted by name.
	 *
	 * @param folderPath the path of the folder to list files from
	 * @param extensions optional file extensions to filter the files
	 * @return the files of that folder, sorted by name, or an empty list
	 */
	public List<FileInfoDto> listFilesWithInfo(String folderPath, String... extensions) {
		Path dir = Paths.get(folderPath).normalize();

		try {
			if (!Files.exists(dir)) {
				return List.of();
			}

			List<FileInfoDto> out = new ArrayList<>();

			try (var stream = Files.list(dir)) {
				stream
						.filter(Files::isRegularFile)
						.filter(this::passesValidation)
						.filter(acceptsExtension(extensions))
						.forEach(p -> {
							try {
								BasicFileAttributes attrs = Files.readAttributes(p, BasicFileAttributes.class);

								long createdMs = attrs.creationTime() != null
										? attrs.creationTime().toMillis()
										: attrs.lastModifiedTime().toMillis();

								long modifiedMs = attrs.lastModifiedTime() != null
										? attrs.lastModifiedTime().toMillis()
										: createdMs;

								out.add(new FileInfoDto(
										p.getFileName().toString(),
										attrs.size(),
										createdMs,
										modifiedMs
								));
							} catch (Exception e) {
								logger.warn("Skipping file due to read error: {}", p, e);
							}
						});
			}

			out.sort(Comparator.comparing(FileInfoDto::getName, String.CASE_INSENSITIVE_ORDER));

			return out;
		} catch (IOException e) {
			logger.error("Failed to list files in folder: {}", folderPath, e);
			return List.of();
		}
	}
	
	/**
	 * Reports whether the FileFilter accepts the given file. Validation failures are
	 * expected here (disallowed extension, suspicious content), so they are logged at
	 * debug level instead of aborting the listing.
	 *
	 * @param path the file to validate
	 * @return true when the file passes validation
	 */
	private boolean passesValidation(Path path) {
		try {
			fileFilter.validate(path);
			return true;
		} catch (Exception e) {
			logger.debug("File validation failed for {}: {}", path, e.getMessage());
			return false;
		}
	}
	
	/**
	 * Builds the predicate that keeps only the given extensions. An empty or null
	 * array keeps every file, so callers that do not care about extensions are not
	 * forced to pass any.
	 *
	 * @param extensions the allowed extensions, may be empty
	 * @return a predicate accepting the files whose name ends with one of them
	 */
	private Predicate<Path> acceptsExtension(String[] extensions) {
		if (extensions == null || extensions.length == 0) {
			return p -> true;
		}
		return p -> {
			String fileName = p.getFileName().toString().toLowerCase();
			for (String ext : extensions) {
				if (fileName.endsWith(ext.toLowerCase())) {
					return true;
				}
			}
			return false;
		};
	}

}
