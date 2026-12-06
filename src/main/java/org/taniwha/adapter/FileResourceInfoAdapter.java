package org.taniwha.adapter;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import org.taniwha.dto.FileInfoDto;
import org.taniwha.model.FileCategory;
import org.taniwha.port.InfoPort;
import org.taniwha.security.FileFilter;
import org.taniwha.selector.DirectorySelector;

/**
 * Output adapter for managing resource information stored in the file system.
 */
@Component
@Qualifier("simple")
public class FileResourceInfoAdapter implements InfoPort {
	
	/**
	 * Logger for logging messages related to file listing and validation.
	 */	
	private static final Logger logger = LoggerFactory.getLogger(FileResourceInfoAdapter.class);
	
	/**
	 * The DirectorySelector used to select the directory based on the file category.
	 */
	private final DirectorySelector directorySelector;
	
	/**
	 * The FileFilter used to validate the files in the selected directory.
	 */
	private final FileFilter fileFilter;
	
	/**
	 * Constructs a new FileResourceInfoAdapter with the specified DirectorySelector and FileFilter.
	 *
	 * @param directorySelector the DirectorySelector to use for selecting directories
	 * @param fileFilter the FileFilter to use for validating files
	 */
	public FileResourceInfoAdapter(DirectorySelector directorySelector, FileFilter fileFilter) {
		this.directorySelector = directorySelector;
		this.fileFilter = fileFilter;
	}
	
	/**
	 * {@inheritDoc}
	 * <p>This implementation lists the resource information for files in the directory corresponding to the specified file category.
	 * It filters and validates the files, retrieves their metadata, and returns a list of FileInfoDto objects.</p>
	 */
	@Override
	public List<FileInfoDto> listAll(FileCategory category) {
		Path directory = directorySelector.selectDirectory(category);
		try {
            if (!Files.exists(directory)) {
                return List.of();
            }
            List<FileInfoDto> out = new ArrayList<>();
            try (var stream = Files.list(directory)) {
                stream
                        .filter(Files::isRegularFile)
                        .forEach(p -> {
                            try {
                                fileFilter.validate(p);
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
                                logger.warn("Skipping file due to validation/read error: {}", p, e);
                            }
                        });
            }
            out.sort(Comparator.comparing(FileInfoDto::getName, String.CASE_INSENSITIVE_ORDER));
            return out;
        } catch (IOException e) {
            logger.error("Failed to list files with info for category={}", category, e);
            return List.of();
        }
	}

}
