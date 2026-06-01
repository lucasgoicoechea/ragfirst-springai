package com.lucasdev.ragfirst.service;

import java.util.List;
import java.util.Map;

import com.lucasdev.ragfirst.api.AnswerResponse;
import com.lucasdev.ragfirst.api.AskQuestionRequest;
import com.lucasdev.ragfirst.api.DocumentReceipt;
import com.lucasdev.ragfirst.api.IngestDocumentRequest;
import com.lucasdev.ragfirst.api.ReferenceExcerpt;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.vectorstore.QuestionAnswerAdvisor;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.stereotype.Service;

@Service
public class RagService {

	private static final int MAX_EXCERPT_LENGTH = 240;
	private static final int TOP_K = 4;

	private final VectorStore vectorStore;
	private final ChatClient chatClient;

	public RagService(VectorStore vectorStore, ChatClient.Builder chatClientBuilder) {
		this.vectorStore = vectorStore;
		this.chatClient = chatClientBuilder
				.defaultSystem("""
						You are a precise assistant. Answer using the retrieved context.
						If the context does not contain enough information, say so clearly.
						Do not invent facts.
						""")
				.build();
	}

	public DocumentReceipt ingest(IngestDocumentRequest request) {
		Document document = new Document(request.content(), Map.of("source", request.source()));
		vectorStore.add(List.of(document));

		return new DocumentReceipt(request.source(), request.content().length(), "indexed");
	}

	public AnswerResponse ask(AskQuestionRequest request) {
		SearchRequest searchRequest = SearchRequest.builder()
				.query(request.question())
				.topK(TOP_K)
				.build();

		List<ReferenceExcerpt> references = vectorStore.similaritySearch(searchRequest).stream()
				.map(this::toReference)
				.toList();

		String answer = chatClient.prompt()
				.advisors(QuestionAnswerAdvisor.builder(vectorStore)
						.searchRequest(searchRequest)
						.build())
				.user(request.question())
				.call()
				.content();

		return new AnswerResponse(answer, references);
	}

	private ReferenceExcerpt toReference(Document document) {
		String text = document.getText();
		String excerpt = text.length() <= MAX_EXCERPT_LENGTH
				? text
				: text.substring(0, MAX_EXCERPT_LENGTH) + "…";

		return new ReferenceExcerpt(
				String.valueOf(document.getMetadata().getOrDefault("source", "unknown")),
				excerpt);
	}
}
