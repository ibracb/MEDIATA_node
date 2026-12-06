package org.taniwha.port;

import java.util.List;

import org.taniwha.dto.FileInfoDto;
import org.taniwha.model.FileCategory;

/**
 * Output port for retrieving information about resources in a specified category.
 */
public interface InfoPort {
	
	/**
	 * Lists all information about resources in the specified category.
	 *
	 * @param category the category of resources to retrieve information for
	 * @return a list of resource information for the specified category.
	 */
	List<FileInfoDto> listAll(FileCategory category);

}
