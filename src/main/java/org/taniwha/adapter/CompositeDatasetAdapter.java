package org.taniwha.adapter;

import java.util.LinkedList;
import java.util.List;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;
import org.taniwha.dto.FileInfoDto;
import org.taniwha.port.DatasetPort;

/**
 * Output adapter that aggregates multiple DatasetPort implementations into a single composite adapter.
 */
@Component
@Primary
@Qualifier("composite")
public class CompositeDatasetAdapter implements DatasetPort {
	
	/**
	 * The sources to aggregate.
	 */
	private final List<DatasetPort> sources;
	
	/**
	 * Constructs a new CompositeDatasetAdapter with the specified sources.
	 *
	 * @param sources the DatasetPort implementations to aggregate
	 */
	public CompositeDatasetAdapter(@Qualifier("simple") List<DatasetPort> sources) {
		this.sources = sources;
	}
	
	/**
	 * {@inheritDoc}
	 * <p>This implementation aggregates the results from all underlying sources.</p>
	 */
	@Override
	public List<String> listAllNames() {
		List<String> datasets = new LinkedList<>();
		sources.forEach(source -> datasets.addAll(source.listAllNames()));
		return datasets;
	}
	
	/**
	 * {@inheritDoc}
	 * <p>This implementation passes the category down to every source and aggregates
	 * their results.</p>
	 */
	@Override
	public List<FileInfoDto> listInfos() {
		List<FileInfoDto> datasets = new LinkedList<>();
		sources.forEach(source -> datasets.addAll(source.listInfos()));
		return datasets;
	}

}
