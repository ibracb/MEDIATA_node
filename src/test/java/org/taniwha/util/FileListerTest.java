package org.taniwha.util;

import static org.junit.jupiter.api.Assertions.*;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.taniwha.security.AllowedExtensions;
import org.taniwha.security.FileFilter;

class FileListerTest {
	
	private FileFilter fileFilter;
	
	private FileLister fileLister;
	
	@TempDir
	Path tempBase;
	
	@BeforeEach
	void setUp() {
		fileFilter = new FileFilter();
		fileLister = new FileLister(fileFilter);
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
	

}
