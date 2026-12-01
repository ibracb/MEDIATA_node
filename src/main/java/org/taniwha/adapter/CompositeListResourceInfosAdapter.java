package org.taniwha.adapter;

import java.util.LinkedList;
import java.util.List;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;
import org.taniwha.dto.FileInfoDto;
import org.taniwha.model.FileCategory;
import org.taniwha.port.ListResourceInfosPort;

/**
 * Composite adapter that aggregates multiple ListResourceInfosPort sources into a single list.
 */
@Component
@Primary
@Qualifier("composite")
public class CompositeListResourceInfosAdapter implements ListResourceInfosPort {
	
	/**
	 * The sources to aggregate.
	 */
	private final List<ListResourceInfosPort> sources;
	
	/**
	 * Constructs a new CompositeListResourceInfosAdapter with the specified sources.
	 *
	 * @param sources the ListResourceInfosPort implementations to aggregate
	 */
	public CompositeListResourceInfosAdapter(@Qualifier("simple") List<ListResourceInfosPort> sources) {
		this.sources = sources;
	}
	
	/**
	 * {@inheritDoc}
	 * <p>This implementation aggregates the results from all underlying sources.</p>
	 */
	@Override
	public List<FileInfoDto> list(FileCategory category) {
		List<FileInfoDto> resources = new LinkedList<>();
		sources.forEach(source -> resources.addAll(source.list(category)));
		return resources;
	}

}
