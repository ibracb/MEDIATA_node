package org.taniwha.adapter;

import java.util.LinkedList;
import java.util.List;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;
import org.taniwha.dto.FileInfoDto;
import org.taniwha.model.FileCategory;
import org.taniwha.port.InfoPort;

/**
 * Composite adapter that aggregates multiple InfoPort sources into a single list.
 */
@Component
@Primary
@Qualifier("composite")
public class CompositeResourceInfoAdapter implements InfoPort {
	
	/**
	 * The sources to aggregate.
	 */
	private final List<InfoPort> sources;
	
	/**
	 * Constructs a new ResourceInfoAdapter with the specified sources.
	 *
	 * @param sources the InfoPort implementations to aggregate
	 */
	public CompositeResourceInfoAdapter(@Qualifier("simple") List<InfoPort> sources) {
		this.sources = sources;
	}
	
	/**
	 * {@inheritDoc}
	 * <p>This implementation aggregates the results from all underlying sources.</p>
	 */
	@Override
	public List<FileInfoDto> listAll(FileCategory category) {
		List<FileInfoDto> resources = new LinkedList<>();
		sources.forEach(source -> resources.addAll(source.listAll(category)));
		return resources;
	}

}
