# RAG First · Spring AI

[English](#english) · [Español](#español)

[![Java](https://img.shields.io/badge/Java-17-ED8B00?logo=openjdk&logoColor=white)](https://openjdk.org/)
[![Spring Boot](https://img.shields.io/badge/Spring_Boot-3.5.14-6DB33F?logo=springboot&logoColor=white)](https://spring.io/projects/spring-boot)
[![Spring AI](https://img.shields.io/badge/Spring_AI-1.1.7-6DB33F)](https://spring.io/projects/spring-ai)
[![PostgreSQL](https://img.shields.io/badge/PostgreSQL-PGvector-4169E1?logo=postgresql&logoColor=white)](https://github.com/pgvector/pgvector)
[![License](https://img.shields.io/badge/License-MIT-blue.svg)](LICENSE)

A portfolio-ready Retrieval-Augmented Generation application built with **Spring AI**, **OpenAI** and **PGvector**. It exposes a validated REST API and a lightweight browser interface to index private knowledge, retrieve semantically relevant context and generate grounded answers with source excerpts.

> **Why this repository exists:** to demonstrate the fundamentals behind a RAG pipeline with a small codebase that can be reviewed, executed and extended without hiding the architecture behind unnecessary complexity.

---

## English

### At a glance

| Area | Implementation |
|---|---|
| AI orchestration | Spring AI `ChatClient` and `QuestionAnswerAdvisor` |
| Retrieval | Semantic similarity search with PGvector and cosine distance |
| Model provider | OpenAI chat completions and embeddings |
| Backend | Java 17, Spring Boot, Bean Validation and REST |
| Local environment | Docker Compose with PostgreSQL and the PGvector extension |
| Verification | MVC contract tests with mocked AI boundaries |
| Automation | GitHub Actions verification and monthly Dependabot updates |
| User experience | Dependency-free browser interface for ingestion and questions |

### Key features

- Index domain-specific text with source metadata.
- Generate embeddings and persist them in PostgreSQL with PGvector.
- Retrieve the four most relevant documents for each question.
- Enrich model prompts with retrieved context through Spring AI.
- Return both the generated answer and auditable source excerpts.
- Validate API payloads and expose structured validation errors.
- Run the complete local infrastructure with Docker Compose.
- Verify every push and pull request through GitHub Actions.

### What this project solves

Large language models can answer fluently while still lacking your private or domain-specific knowledge. RAG reduces that problem:

1. Your text is converted into embeddings and stored in PGvector.
2. A question is converted into an embedding.
3. The closest documents are retrieved.
4. Spring AI adds that context to the model prompt.
5. The API returns the grounded answer and the retrieved references.

This project intentionally stays small enough to study. It is a learning foundation, not a production-ready knowledge platform.

### How the pipeline works

```mermaid
flowchart LR
    A[Domain text] --> B[OpenAI embedding model]
    B --> C[(PGvector)]
    D[User question] --> E[Similarity search]
    C --> E
    E --> F[Relevant context]
    D --> G[Spring AI QuestionAnswerAdvisor]
    F --> G
    G --> H[OpenAI chat model]
    H --> I[Grounded answer and references]
```

### Quick start

#### Requirements

| Tool | Required version or purpose |
|---|---|
| Java | 17 or newer |
| Docker | Runs PostgreSQL with the PGvector extension |
| OpenAI API key | Generates embeddings and chat completions |
| Maven | Optional: the Maven Wrapper is included |

#### 1. Configure your API key

PowerShell:

```powershell
$env:OPENAI_API_KEY = "your-api-key"
```

Bash:

```bash
export OPENAI_API_KEY="your-api-key"
```

Never commit API keys. The `.env.example` file documents the supported variables, but `.env` is intentionally ignored by Git.

#### 2. Start PGvector

```bash
docker compose up -d
```

#### 3. Run the application

Windows:

```powershell
.\mvnw.cmd spring-boot:run
```

Linux or macOS:

```bash
./mvnw spring-boot:run
```

#### 4. Open the browser interface

Visit [http://localhost:8080](http://localhost:8080), index a document and ask a question about it.

> Prefer an API client? Open [`examples/demo-requests.http`](examples/demo-requests.http) in IntelliJ IDEA or VS Code with a compatible HTTP client extension and execute the complete flow step by step.

### Use the REST API

#### Health check

```bash
curl http://localhost:8080/api/health
```

Expected response:

```json
{"status":"up"}
```

#### Index a document

```bash
curl -X POST http://localhost:8080/api/documents \
  -H "Content-Type: application/json" \
  -d '{
    "source": "team-handbook.md",
    "content": "Pull requests must remain small, focused and easy to review."
  }'
```

Expected response:

```json
{
  "source": "team-handbook.md",
  "characters": 65,
  "status": "indexed"
}
```

#### Ask a grounded question

```bash
curl -X POST http://localhost:8080/api/chat \
  -H "Content-Type: application/json" \
  -d '{"question":"How should pull requests be prepared?"}'
```

Response shape:

```json
{
  "answer": "Pull requests should remain small, focused and easy to review.",
  "references": [
    {
      "source": "team-handbook.md",
      "excerpt": "Pull requests must remain small, focused and easy to review."
    }
  ]
}
```

### Code architecture

```text
Browser or API client
        |
        v
   RagController
        |
        v
     RagService
     /       \
    v         v
ChatClient  VectorStore
  OpenAI      PGvector
```

| Component | Responsibility |
|---|---|
| `RagController` | Defines health, ingestion and chat HTTP endpoints |
| `RagService` | Stores documents, retrieves references and invokes the RAG advisor |
| `QuestionAnswerAdvisor` | Adds relevant PGvector context to the chat prompt |
| `PgVectorStore` | Persists embeddings and performs similarity search |
| `index.html` | Provides a dependency-free browser interface |

### Engineering decisions

| Decision | Why |
|---|---|
| Return source excerpts with every answer | A RAG answer should be auditable instead of behaving like an opaque chat response |
| Keep ingestion and question answering behind REST contracts | The backend remains usable from the included UI or any external client |
| Use explicit schema initialization locally | New contributors can run the project without manual database setup |
| Mock AI boundaries in controller tests | HTTP contracts remain deterministic and do not consume API credits |
| Document production gaps explicitly | A portfolio project should communicate tradeoffs honestly, not pretend a learning scope is production-ready |

### Configuration

| Variable | Default | Purpose |
|---|---|---|
| `OPENAI_API_KEY` | No default | Required OpenAI credential |
| `OPENAI_CHAT_MODEL` | `gpt-4.1-mini` | Model used to answer questions |
| `OPENAI_EMBEDDING_MODEL` | `text-embedding-3-small` | Model used to create vectors |
| `DB_URL` | `jdbc:postgresql://localhost:5432/rag_db` | PostgreSQL JDBC connection |
| `DB_USERNAME` | `rag_app` | PostgreSQL user |
| `DB_PASSWORD` | `rag_password` | PostgreSQL password |

Spring AI initializes the `vector_store` schema because `spring.ai.vectorstore.pgvector.initialize-schema` is explicitly enabled. This is convenient for local development.

### Test the project

Windows:

```powershell
.\mvnw.cmd test
```

Linux or macOS:

```bash
./mvnw test
```

The controller tests verify the health endpoint, browser interface, validation errors, document ingestion and grounded-answer response contract without making real OpenAI requests.

Verified locally:

```text
Tests run: 5, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
```

GitHub Actions runs the same Maven verification and validates the Docker Compose file on every push and pull request to `main`.

### Important limitations

- One request stores one document. Real systems usually split long files into chunks before indexing.
- There is no authentication, authorization or tenant isolation.
- There is no rate limiting, retry policy or cost monitoring.
- The local schema initialization strategy is convenient for development, not a replacement for migrations.
- Changing the embedding model may change vector dimensions. Recreate the vector table or migrate it deliberately.

### Suggested next steps

1. Add document chunking and PDF ingestion.
2. Add integration tests with Testcontainers.
3. Introduce metadata filters and tenant isolation.
4. Add observability and token-cost monitoring.
5. Replace local schema initialization with versioned database migrations.

---

## Español

### Resumen ejecutivo

| Área | Implementación |
|---|---|
| Orquestación de IA | Spring AI `ChatClient` y `QuestionAnswerAdvisor` |
| Recuperación | Búsqueda semántica con PGvector y distancia coseno |
| Proveedor de modelos | Chat completions y embeddings de OpenAI |
| Backend | Java 17, Spring Boot, Bean Validation y REST |
| Entorno local | Docker Compose con PostgreSQL y la extensión PGvector |
| Verificación | Tests de contrato MVC con límites de IA simulados |
| Automatización | Verificación con GitHub Actions y actualizaciones mensuales de Dependabot |
| Experiencia de uso | Interfaz web sin dependencias para ingesta y consultas |

### Funcionalidades principales

- Indexación de texto específico del dominio con metadata de origen.
- Generación de embeddings y persistencia en PostgreSQL con PGvector.
- Recuperación de los cuatro documentos más relevantes para cada consulta.
- Enriquecimiento del prompt mediante Spring AI y el contexto recuperado.
- Respuestas acompañadas por fragmentos de origen auditables.
- Validación de payloads y errores estructurados.
- Infraestructura local ejecutable con Docker Compose.
- Verificación automática de pushes y pull requests mediante GitHub Actions.

### Qué problema resuelve este proyecto

Los modelos de lenguaje pueden responder con fluidez y, aun así, desconocer tu información privada o específica del dominio. RAG reduce ese problema:

1. Tu texto se transforma en embeddings y se almacena en PGvector.
2. La pregunta se transforma en un embedding.
3. Se recuperan los documentos más cercanos.
4. Spring AI agrega ese contexto al prompt del modelo.
5. La API devuelve la respuesta fundamentada y las referencias recuperadas.

El proyecto se mantiene intencionalmente pequeño para que puedas estudiarlo. Es una base de aprendizaje, no una plataforma documental lista para producción.

### Cómo funciona el pipeline

```mermaid
flowchart LR
    A[Texto del dominio] --> B[Modelo de embeddings de OpenAI]
    B --> C[(PGvector)]
    D[Pregunta del usuario] --> E[Búsqueda por similitud]
    C --> E
    E --> F[Contexto relevante]
    D --> G[Spring AI QuestionAnswerAdvisor]
    F --> G
    G --> H[Modelo de chat de OpenAI]
    H --> I[Respuesta fundamentada y referencias]
```

### Inicio rápido

#### Requisitos

| Herramienta | Versión requerida o propósito |
|---|---|
| Java | 17 o superior |
| Docker | Ejecuta PostgreSQL con la extensión PGvector |
| API key de OpenAI | Genera embeddings y respuestas |
| Maven | Opcional: el repositorio incluye Maven Wrapper |

#### 1. Configurá tu API key

PowerShell:

```powershell
$env:OPENAI_API_KEY = "tu-api-key"
```

Bash:

```bash
export OPENAI_API_KEY="tu-api-key"
```

Nunca subas credenciales al repositorio. El archivo `.env.example` documenta las variables disponibles, pero `.env` está excluido de Git.

#### 2. Iniciá PGvector

```bash
docker compose up -d
```

#### 3. Ejecutá la aplicación

Windows:

```powershell
.\mvnw.cmd spring-boot:run
```

Linux o macOS:

```bash
./mvnw spring-boot:run
```

#### 4. Abrí la interfaz web

Visitá [http://localhost:8080](http://localhost:8080), indexá un documento y hacé una pregunta sobre su contenido.

> ¿Preferís usar un cliente API? Abrí [`examples/demo-requests.http`](examples/demo-requests.http) desde IntelliJ IDEA o VS Code con una extensión HTTP compatible y ejecutá el flujo completo paso a paso.

### Usá la API REST

#### Verificá el estado

```bash
curl http://localhost:8080/api/health
```

Respuesta esperada:

```json
{"status":"up"}
```

#### Indexá un documento

```bash
curl -X POST http://localhost:8080/api/documents \
  -H "Content-Type: application/json" \
  -d '{
    "source": "manual-del-equipo.md",
    "content": "Los pull requests deben ser pequeños, enfocados y fáciles de revisar."
  }'
```

#### Hacé una pregunta fundamentada

```bash
curl -X POST http://localhost:8080/api/chat \
  -H "Content-Type: application/json" \
  -d '{"question":"¿Cómo debemos preparar los pull requests?"}'
```

La respuesta incluye el texto generado y los fragmentos recuperados desde PGvector.

### Arquitectura

```text
Navegador o cliente API
          |
          v
     RagController
          |
          v
       RagService
       /       \
      v         v
 ChatClient   VectorStore
   OpenAI       PGvector
```

| Componente | Responsabilidad |
|---|---|
| `RagController` | Expone los endpoints HTTP de estado, ingesta y consulta |
| `RagService` | Almacena documentos, recupera referencias e invoca el advisor RAG |
| `QuestionAnswerAdvisor` | Agrega al prompt el contexto relevante almacenado en PGvector |
| `PgVectorStore` | Persiste embeddings y ejecuta búsquedas por similitud |
| `index.html` | Provee una interfaz web sin dependencias adicionales |

### Decisiones de ingeniería

| Decisión | Motivo |
|---|---|
| Devolver fragmentos de origen con cada respuesta | Una respuesta RAG debe ser auditable y no comportarse como una caja negra |
| Separar ingesta y consultas mediante contratos REST | El backend funciona con la interfaz incluida o con cualquier cliente externo |
| Inicializar explícitamente el esquema en desarrollo | Un nuevo colaborador puede ejecutar el proyecto sin configurar manualmente la base |
| Simular los límites de IA en los tests de controlador | Los contratos HTTP son determinísticos y no consumen créditos |
| Documentar las brechas de producción | Un proyecto de portfolio debe explicar sus tradeoffs con honestidad |

### Limitaciones importantes

- Cada request almacena un documento. Un sistema real suele dividir archivos extensos en fragmentos antes de indexarlos.
- No hay autenticación, autorización ni aislamiento por tenant.
- No hay rate limiting, política de reintentos ni monitoreo de costos.
- La inicialización automática del esquema facilita el desarrollo local, pero no reemplaza migraciones versionadas.
- Cambiar el modelo de embeddings puede modificar la dimensión de los vectores. Recreá la tabla o migrala deliberadamente.

### Próximos pasos sugeridos

1. Agregar fragmentación de documentos e ingesta de PDF.
2. Incorporar tests de integración con Testcontainers.
3. Agregar filtros por metadata y aislamiento por tenant.
4. Incorporar observabilidad y monitoreo de costos.
5. Reemplazar la inicialización automática por migraciones versionadas.

---

## References

- [Spring AI: Retrieval-Augmented Generation](https://docs.spring.io/spring-ai/reference/api/retrieval-augmented-generation.html)
- [Spring AI: PGvector](https://docs.spring.io/spring-ai/reference/api/vectordbs/pgvector.html)
- [Spring AI: Getting Started](https://docs.spring.io/spring-ai/reference/getting-started.html)

## Acknowledgements

This independent implementation was initially inspired by the educational video [Build Your First RAG App with Spring AI - Complete Tutorial](https://www.youtube.com/watch?v=IzrUW6J6-DU) by CodeSpy. The repository has its own architecture, API contracts, documentation and browser interface.

## License

Distributed under the [MIT License](LICENSE).
