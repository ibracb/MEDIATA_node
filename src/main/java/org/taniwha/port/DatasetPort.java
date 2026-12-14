package org.taniwha.port;

import java.util.List;

import org.taniwha.dto.FileInfoDto;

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

	/**
	 * Lists all datasets available with the metadata the source can provide.
	 * <p>
	 * The result describes exactly the same datasets as {@link #listAllNames()}: a
	 * source must never list a name here that it does not list there, because the
	 * discovery catalog shows these entries and then downloads them by name.
	 * </p>
	 * <p>
	 * {@code sizeBytes}, {@code createdAtMs} and {@code lastModifiedAtMs} are {@code 0}
	 * when the source cannot tell (a database table has no size or timestamps), so
	 * consumers must treat {@code 0} as "unknown" rather than as a real value.
	 * </p>
	 *
	 * @return the datasets of every source, with the metadata each source provides.
	 */
	List<FileInfoDto> listInfos();

}
