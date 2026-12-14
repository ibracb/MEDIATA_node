package org.taniwha.config;

import java.util.List;

import org.springframework.boot.context.properties.bind.Bindable;
import org.springframework.boot.context.properties.bind.Binder;
import org.springframework.core.env.Environment;

/**
 * Connection settings of the file-system dataset sources declared for this node.
 * <p>
 * Each technology gets its own configuration class bound to its own property
 * section ({@code app.sources.file-system} here, {@code app.sources.sql} for a future
 * SQL source, and so on), so adding a technology never modifies an existing
 * configuration class.
 * </p>
 * <p>
 * The section is a list: one entry per connection. An empty or missing section
 * means the node keeps listing the default {@code ${app.path}/datasets} folder.
 * </p>
 */
public final class FileSystemSourceProperties {

	/**
	 * Property section bound by this class, one indexed entry per connection.
	 */
	private static final String PROPERTY_PREFIX = "app.sources.file-system";

	/**
	 * Binds the {@code app.sources.file-system[*]} section of the given environment.
	 *
	 * @param environment the environment holding the node configuration
	 * @return the bound sources, an empty list when the section is not configured
	 */
	public static FileSystemSourceProperties from(Environment environment) {
		List<FileSource> sources = Binder.get(environment)
				.bind(PROPERTY_PREFIX, Bindable.listOf(FileSource.class))
				.orElse(List.of());
		return new FileSystemSourceProperties(sources);
	}

	/**
	 * The configured connections, in configuration order.
	 */
	private final List<FileSource> sources;

	/**
	 * Constructs the holder with the given connections.
	 *
	 * @param sources the configured connections, may be {@code null}
	 */
	public FileSystemSourceProperties(List<FileSource> sources) {
		this.sources = sources == null ? List.of() : List.copyOf(sources);
	}

	/**
	 * Returns the configured connections.
	 *
	 * @return the configured connections, never {@code null}
	 */
	public List<FileSource> getSources() {
		return sources;
	}

	/**
	 * A single file-system connection.
	 *
	 * @param path folder holding the datasets; blank means the default
	 *             {@code ${app.path}/datasets} folder
	 * @param name namespace prefix added to every listed name; must stay blank
	 *             until route resolution strips namespaces
	 */
	public record FileSource(String path, String name) {

		/**
		 * Reports whether this connection declares a folder of its own.
		 *
		 * @return {@code true} when {@code path} holds a usable value
		 */
		public boolean hasPath() {
			return path != null && !path.isBlank();
		}

		/**
		 * Reports whether this connection declares a namespace.
		 *
		 * @return {@code true} when {@code name} holds a usable value
		 */
		public boolean hasName() {
			return name != null && !name.isBlank();
		}
	}
}
