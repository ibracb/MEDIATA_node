package org.taniwha.port;

import java.util.List;

import org.taniwha.dto.FileInfoDto;
import org.taniwha.model.FileCategory;

/**
 * Port interface for listing resource information.
 */
public interface ListResourceInfosPort {
	
	/**
	 * Lists the resource information for the specified file category.
	 *
	 * @param category the file category to list resources for
	 * @return a list of metadata information for the resources in the specified category
	 */
	List<FileInfoDto> list(FileCategory category);

}
