package com.lucasdev.ragfirst.api;

import java.util.List;

public record AnswerResponse(String answer, List<ReferenceExcerpt> references) {
}
