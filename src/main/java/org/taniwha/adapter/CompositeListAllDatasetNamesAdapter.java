package org.taniwha.adapter;

import java.util.LinkedList;
import java.util.List;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;
import org.taniwha.port.ListAllDatasetNamesPort;

/**
 * Composite adapter that aggregates multiple ListAllDatasetNamesPort sources into a single list.
 */
@Component
@Primary
@Qualifier("composite")
public class CompositeListAllDatasetNamesAdapter implements ListAllDatasetNamesPort {
	
	/**
	 * The sources to aggregate.
	 */
	private final List<ListAllDatasetNamesPort> sources;
	
	/**
	 * Constructs a new CompositeListAllDatasetNamesAdapter with the specified sources.
	 *
	 * @param sources the ListAllDatasetNamesPort implementations to aggregate
	 */
	public CompositeListAllDatasetNamesAdapter(@Qualifier("simple") List<ListAllDatasetNamesPort> sources) {
		this.sources = sources;
	}
	
	/**
	 * {@inheritDoc}
	 * <p>This implementation aggregates the results from all underlying sources.</p>
	 */
	@Override
	public List<String> list() {
		List<String> datasets = new LinkedList<>();
		sources.forEach(source -> datasets.addAll(source.list()));
		return datasets;
	}

}
