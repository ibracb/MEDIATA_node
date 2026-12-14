package org.taniwha.util;

import static org.junit.jupiter.api.Assertions.*;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.taniwha.dto.FileInfoDto;
import org.taniwha.model.FileCategory;
import org.taniwha.security.AllowedExtensions;
import org.taniwha.security.FileFilter;
import org.taniwha.selector.DirectorySelector;

class FileListerTest {
	
	private FileFilter fileFilter;
	
	private FileLister fileLister;
	
	@TempDir
	Path tempBase;
	
	@BeforeEach
	void setUp() {
		fileFilter = new FileFilter();
		fileLister = new FileLister(fileFilter, new DirectorySelector(tempBase.toString()));
	}
	
	@Test
	void test_givenExistingFolderPath_andAllowedExtensions_whenListFiles_thenReturnFileNames() throws Exception {
		// Arrange
		Path tempDir = Files.createTempDirectory(tempBase, "testDir");
		Path file1 = Files.createTempFile(tempDir, "file1", ".csv");
		Path file2 = Files.createTempFile(tempDir, "file2", ".xlsx");
		
		// Act
		List<String> fileNames = fileLister.listFiles(tempDir.toString());
		
		// Assert
		assertTrue(fileNames.contains(file1.getFileName().toString()));
		assertTrue(fileNames.contains(file2.getFileName().toString()));
		assertEquals(2, fileNames.size());
	}
	
	@Test
	void test_givenExistingFolderPath_andNoFiles_whenListFiles_thenReturnEmptyList() throws Exception {
		// Arrange
		Path tempDir = Files.createTempDirectory(tempBase, "testDir");
		
		// Act
		List<String> fileNames = fileLister.listFiles(tempDir.toString());
		
		// Assert
		assertTrue(fileNames.isEmpty());
	}
	
	@Test
	void test_givenNonExistingFolderPath_whenListFiles_thenReturnEmptyList() {
		// Arrange
		Path nonExistingDir = tempBase.resolve("nonExistingDir");
		
		// Act
		List<String> fileNames = fileLister.listFiles(nonExistingDir.toString());
		
		// Assert
		assertTrue(fileNames.isEmpty());
	}
	
	@Test
	void test_givenExistingFolderPath_andDisallowedExtensions_whenListFiles_thenReturnEmptyList() throws Exception {
		// Arrange
		Path tempDir = Files.createTempDirectory(tempBase, "testDir");
		Files.createTempFile(tempDir, "file1", ".txt");
		Files.createTempFile(tempDir, "file2", ".yaml");
		
		// Act
		List<String> fileNames = fileLister.listFiles(tempDir.toString());
		
		// Assert
		assertTrue(fileNames.isEmpty());
	}
	
	@Test
	void test_givenExistingFolderPath_andMixedExtensions_whenListFiles_thenReturnOnlyAllowedFileNames() throws Exception {
		// Arrange
		Path tempDir = Files.createTempDirectory(tempBase, "testDir");
		Path allowedFile = Files.createTempFile(tempDir, "file1", ".csv");
		Path disallowedFile = Files.createTempFile(tempDir, "file2", ".yaml");
		
		// Act
		List<String> fileNames = fileLister.listFiles(tempDir.toString());
		
		// Assert
		assertTrue(fileNames.contains(allowedFile.getFileName().toString()));
		assertFalse(fileNames.contains(disallowedFile.getFileName().toString()));
		assertEquals(1, fileNames.size());
	}
	
	@Test
	void test_givenExactlyAllowedExtensionFile_whenListFilesWithExactlyAllowedExtensions_thenReturnIt() throws Exception {
	    Path tempDir = Files.createTempDirectory(tempBase, "testDir");
	    Path csv = Files.createTempFile(tempDir, "sample_dataset_1", ".csv");

	    List<String> fileNames = fileLister.listFiles(tempDir.toString(), AllowedExtensions.getExtensions());

	    assertEquals(List.of(csv.getFileName().toString()), fileNames);
	}

	@Test
	void test_listFilesWithInfo_returnsMetadataSortedByName() throws Exception {
		Path tempDir = Files.createTempDirectory(tempBase, "testDir");
		Files.writeString(Files.createFile(tempDir.resolve("b.csv")), "col1,col2\n1,2\n");
		Files.writeString(Files.createFile(tempDir.resolve("a.csv")), "col1,col2\n3,4\n");

		List<FileInfoDto> infos = fileLister.listFilesWithInfo(tempDir.toString());

		assertEquals(List.of("a.csv", "b.csv"),
				infos.stream().map(FileInfoDto::getName).toList());
		assertTrue(infos.get(0).getSizeBytes() > 0);
		assertTrue(infos.get(0).getCreatedAtMs() > 0);
		assertTrue(infos.get(0).getLastModifiedAtMs() > 0);
	}

	@Test
	void test_listFilesWithInfo_skipsSubdirectories() throws Exception {
		Path tempDir = Files.createTempDirectory(tempBase, "testDir");
		Files.writeString(Files.createFile(tempDir.resolve("a.csv")), "col1\n1\n");
		Files.createDirectories(tempDir.resolve("subdir"));

		List<FileInfoDto> infos = fileLister.listFilesWithInfo(tempDir.toString());

		assertEquals(1, infos.size());
		assertEquals("a.csv", infos.get(0).getName());
	}

	@Test
	void test_listFilesWithInfo_missingFolder_returnsEmptyList() {
		assertTrue(fileLister.listFilesWithInfo(tempBase.resolve("missing").toString()).isEmpty());
	}

	@Test
	void test_listFilesAndListFilesWithInfo_describeTheSameFiles() throws Exception {
		Path tempDir = Files.createTempDirectory(tempBase, "testDir");
		Files.writeString(Files.createFile(tempDir.resolve("a.csv")), "col1\n1\n");
		Files.writeString(Files.createFile(tempDir.resolve("b.yaml")), "x");

		List<String> names = fileLister.listFiles(tempDir.toString(), AllowedExtensions.getExtensions());
		List<String> namesFromInfo = fileLister
				.listFilesWithInfo(tempDir.toString(), AllowedExtensions.getExtensions())
				.stream()
				.map(FileInfoDto::getName)
				.toList();

		assertEquals(List.of("a.csv"), names);
		assertEquals(names, namesFromInfo);
	}

	@Test
	void test_listFilesWithInfoByCategory_readsTheCategoryFolder() throws Exception {
		Path datasets = Files.createDirectories(tempBase.resolve("datasets"));
		Files.writeString(Files.createFile(datasets.resolve("a.csv")), "col1\n1\n");

		List<FileInfoDto> infos = fileLister.listFilesWithInfo(FileCategory.DATASETS);

		assertEquals(List.of("a.csv"), infos.stream().map(FileInfoDto::getName).toList());
	}
	

}
