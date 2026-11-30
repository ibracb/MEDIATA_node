package org.taniwha.security;

import java.util.Arrays;

import lombok.Getter;

// Validates the file extensions
@Getter
public enum AllowedExtensions {
    CSV("csv"), TSV("tsv"), XLSX("xlsx"), TTL("ttl"), JSON("json");

    private final String extension;

    AllowedExtensions(String extension) {
        this.extension = extension;
    }

    public static boolean isAllowed(String extension) {
        if (extension == null || extension.isBlank()) return false;
        for (AllowedExtensions allowed : values()) {
            if (allowed.getExtension().equalsIgnoreCase(extension)) return true;

        }
        return false;
    }
    
    /**
	 * Returns an array of allowed file extensions as strings.
	 *
	 * @return an array of allowed file extensions
	 */
    public static String[] getExtensions() {
    	return Arrays.stream(values())
    			.map(AllowedExtensions::getExtension)
    			.toArray(String[]::new);
    }
}
