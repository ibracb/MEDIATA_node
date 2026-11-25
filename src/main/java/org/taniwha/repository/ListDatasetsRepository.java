package org.taniwha.repository;

import java.util.List;

/**
 * Repository interface for listing datasets.
 */
public interface ListDatasetsRepository {
	
	/**
	 * Finds all datasets.
	 *
	 * @return a list of dataset names
	 */
	List<String> findAll();

}
