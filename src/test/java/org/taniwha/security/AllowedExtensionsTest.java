package org.taniwha.security;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class AllowedExtensionsTest {

	@Test
	void getExtensions_returnsLowercaseExtensions() {
	    String[] extensions = AllowedExtensions.getExtensions();
	    assertThat(extensions).containsExactly("csv", "tsv", "xlsx", "ttl", "json");
	}

}
