package com.lucasdev.ragfirst.api;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.forwardedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;

import com.lucasdev.ragfirst.service.RagService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(RagController.class)
class RagControllerTest {

	@Autowired
	private MockMvc mockMvc;

	@MockitoBean
	private RagService ragService;

	@Test
	void reportsHealth() throws Exception {
		mockMvc.perform(get("/api/health"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.status").value("up"));
	}

	@Test
	void servesBrowserInterface() throws Exception {
		mockMvc.perform(get("/"))
				.andExpect(status().isOk())
				.andExpect(forwardedUrl("index.html"));
	}

	@Test
	void rejectsBlankQuestions() throws Exception {
		mockMvc.perform(post("/api/chat")
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"question": ""}
								"""))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.error").value("validation_failed"))
				.andExpect(jsonPath("$.fields.question").value("Question is required"));
	}

	@Test
	void indexesDocuments() throws Exception {
		when(ragService.ingest(any())).thenReturn(new DocumentReceipt("handbook.md", 17, "indexed"));

		mockMvc.perform(post("/api/documents")
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"source": "handbook.md", "content": "Spring AI context"}
								"""))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.source").value("handbook.md"))
				.andExpect(jsonPath("$.status").value("indexed"));
	}

	@Test
	void answersQuestionsWithReferences() throws Exception {
		when(ragService.ask(any())).thenReturn(new AnswerResponse(
				"Use retrieved context.",
				List.of(new ReferenceExcerpt("handbook.md", "Spring AI context"))));

		mockMvc.perform(post("/api/chat")
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"question": "How should answers be generated?"}
								"""))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.answer").value("Use retrieved context."))
				.andExpect(jsonPath("$.references[0].source").value("handbook.md"));
	}
}
