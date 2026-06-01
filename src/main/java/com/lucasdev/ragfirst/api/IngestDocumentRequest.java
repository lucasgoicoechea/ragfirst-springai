package com.lucasdev.ragfirst.api;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record IngestDocumentRequest(
		@NotBlank(message = "Source is required")
		@Size(max = 255, message = "Source must contain at most 255 characters")
		String source,
		@NotBlank(message = "Content is required")
		@Size(max = 100_000, message = "Content must contain at most 100000 characters")
		String content) {
}
