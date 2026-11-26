package org.taniwha.port;

import java.util.List;

/**
 * Port for listing all dataset names.
 */
public interface ListAllDatasetNamesPort {
	
	/**
	 * Lists all dataset names.
	 *
	 * @return a list of dataset names
	 */
	List<String> list();

}
