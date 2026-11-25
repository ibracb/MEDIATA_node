package org.taniwha.repository;

import java.util.LinkedList;
import java.util.List;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Repository;

/**
 * Composite repository implementation that aggregates multiple ListDatasetsRepository implementations.
 */
@Repository
@Primary
@Qualifier("composite")
public class CompositeListDatasetsRepository implements ListDatasetsRepository {
	
	/**
	 * The list of ListDatasetsRepository implementations to aggregate.
	 */
	private final List<ListDatasetsRepository> repositories;
	
	/**
	 * Constructs a new CompositeListDatasetsRepository with the specified list of repositories.
	 *
	 * @param repositories the list of ListDatasetsRepository implementations to aggregate
	 */
	public CompositeListDatasetsRepository(@Qualifier("simple") List<ListDatasetsRepository> repositories) {
		this.repositories = repositories;
	}
	
	/**
	 * {@inheritDoc}
	 * <p>This implementation aggregates the results from all underlying repositories.</p>
	 */
	@Override
	public List<String> findAll() {
		List<String> datasets = new LinkedList<>();
		repositories.forEach(repository -> datasets.addAll(repository.findAll()));
		return datasets;
	}

}
