package com.lucasdev.ragfirst.api;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record AskQuestionRequest(
		@NotBlank(message = "Question is required")
		@Size(max = 2_000, message = "Question must contain at most 2000 characters")
		String question) {
}
