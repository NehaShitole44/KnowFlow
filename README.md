# KnowFlow – AI-Powered PDF Document Assistant

KnowFlow is an AI-powered document intelligence platform that allows users to upload PDF documents, search their content semantically, and ask questions using Retrieval-Augmented Generation (RAG).

The application extracts text from PDFs, generates embeddings, retrieves relevant document sections, and uses Google's Gemini AI to generate context-aware answers with source references.

## Features

- **User Authentication:** Register and log in securely with BCrypt password hashing.
- **PDF Upload:** Upload PDF documents with a 25 MB file-size limit.
- **Document Management:** View, download, and delete uploaded PDFs.
- **Text Extraction:** Extract and store text from uploaded PDF documents.
- **Semantic Search:** Find relevant document content using vector embeddings.
- **AI Chat Assistant:** Ask questions about uploaded documents and receive AI-generated answers.
- **Source References:** View the document and text chunks used to generate answers.
- **Chat History:** View and clear previous conversations.
- **User Data Privacy:** Keep documents, search results, and chat history separated by user account.
- **Dashboard:** Monitor uploaded documents and storage usage.
- **Dark Mode:** Switch between dark and light themes.

## Technology Stack

| Category | Technologies |
|---|---|
| Backend | Java 25, Spring Boot |
| Frontend | React, Vite, Tailwind CSS |
| Database | PostgreSQL |
| Vector Search | pgvector |
| AI Model | Google Gemini |
| Embeddings | Gemini Embedding |
| PDF Processing | Apache PDFBox |
| Security | Spring Security, BCrypt |
| Build Tool | Maven |

## Application Architecture

1. User uploads a PDF document.
2. Apache PDFBox extracts its text.
3. Extracted text is divided into smaller chunks.
4. Embeddings are generated for the chunks.
5. The embeddings and document data are stored in PostgreSQL using pgvector.
6. When a user asks a question, KnowFlow generates a query embedding.
7. Semantic search retrieves relevant document chunks.
8. Gemini generates an answer using the retrieved context.
9. The answer and source references are returned to the user.

## Getting Started

### Prerequisites

- Java 25
- PostgreSQL with pgvector extension
- Node.js and npm
- Git
- Google Gemini API key

### 1. Clone the repository

```bash
git clone https://github.com/NehaShitole44/KnowFlow.git
cd knowflow
```

### 2. Configure environment variables

Set the following environment variables before starting the backend:

```powershell
$env:DB_PASSWORD="your_database_password"
$env:GEMINI_API_KEY="your_gemini_api_key"
```

Use your own local credentials. Never commit actual passwords or API keys.

### 3. Configure PostgreSQL

Create a database named:

```sql
CREATE DATABASE knowflow_db;
```

Ensure the pgvector extension is installed and enabled in the database.

Configure the database connection in `src/main/resources/application.properties`.

### 4. Run the backend

From the main project directory:

```powershell
.\mvnw.cmd spring-boot:run
```

Backend URL:

`http://localhost:8081`

### 5. Run the frontend

Open another terminal:

```powershell
cd frontend
npm install
npm run dev
```

Frontend URL:

`http://localhost:5173`

## API Endpoints

| Method | Endpoint | Description |
|---|---|---|
| GET | `/api/health` | Check backend health |
| POST | `/api/auth/register` | Register a user |
| POST | `/api/auth/login` | User login |
| POST | `/api/auth/logout` | User logout |
| GET | `/api/auth/me` | Get current user |
| POST | `/api/documents/upload` | Upload a PDF |
| GET | `/api/documents` | List documents |
| GET | `/api/search` | Semantic document search |
| POST | `/api/chat/ask` | Ask the AI assistant |
| GET | `/api/chat/history` | View chat history |
| DELETE | `/api/chat/history` | Clear chat history |

## Project Structure

```text
knowflow/
├── src/
│   └── main/
│       ├── java/
│       │   └── com/knowflow/knowflow/
│       │       ├── config/
│       │       ├── controller/
│       │       ├── entity/
│       │       ├── repository/
│       │       └── service/
│       └── resources/
├── frontend/
│   ├── src/
│   ├── public/
│   └── package.json
├── .gitignore
├── pom.xml
└── README.md
```

## Future Enhancements

- Cloud deployment
- Improved document retrieval and ranking
- Support for additional document formats
- More advanced analytics and document insights

## Author

Developed as a portfolio project to explore Java, Spring Boot, React, AI integration, vector databases, and Retrieval-Augmented Generation (RAG).