package org.taniwha.port;

import java.util.List;

/**
 * Output port for management of datasets.
 */
public interface DatasetPort {
	
	/**
	 * Lists all dataset names available.
	 *
	 * @return a list of dataset names.
	 */
	List<String> listAllNames();

}
