## Semantic cache for streaming chat

`/api/stream` uses the semantic cache for general chat. The configured cache
uses the `amr-semantic-cache` collection, separate from RAG documents.
Use `/api/stream/tickets` with `message` and `username` to open support tickets
through chat. That endpoint bypasses the cache and has its own conversation history.
The similarity threshold defaults to `0.8`. Override these with
`app.semantic-cache.collection-name` and `app.semantic-cache.similarity-threshold`.

Start Qdrant with `docker compose up -d qdrant`, then restart the application.
Redis is no longer required. The `spring-ai-redis-semantic-cache` dependency
remains because Spring AI 2.0.1 packages the advisor in that module; the cache
is configured with a `QdrantVectorStore` instead of a Redis client.

## Web-search RAG

The lecture's web-search flow is available at `/api/web-search-chat`.
It sends an advanced search to Tavily (five results by default), converts the
results into Spring AI documents, and supplies them to the model through
`RetrievalAugmentationAdvisor`. Chat history is selected by `username`.

Set `TAVILY_API_KEY` in your IDE's run environment, or set `tavily.api-key` in
`application-local.properties` at the project root. That local file is imported
automatically and ignored by Git. The supplied key has been saved there locally.
Keep the existing OpenAI configuration and Qdrant setup available when running
the full application.

Restart the application, then try:

```powershell
curl.exe -G "http://localhost:8099/api/web-search-chat" --data-urlencode "message=What are the latest Java releases?" --data-urlencode "username=amr"
```

To change the result count, set `tavily.max-results` (1–20) in your configuration;
the default is 5. The existing `/api/chat-rag` endpoint continues to use Qdrant.

## Accessing the H2 Console

1. Reload the Maven project in your IDE.
2. Restart the application.
3. Open [http://localhost:8099/h2-console](http://localhost:8099/h2-console) in your browser.
4. Enter the following connection details:

   | Field | Value |
   | --- | --- |
   | Driver Class | `org.h2.Driver` |
   | JDBC URL | `jdbc:h2:file:./data/chat-memory` |
   | User Name | `sa` |
   | Password | Leave empty |

5. Click **Connect**.

To view the stored chat messages, run:

```sql
SELECT * FROM SPRING_AI_CHAT_MEMORY;
```

## Transcription, speech, and image generation

Start the application with `OPEN_AI_KEY` set. These GET requests use OpenAI
and may incur charges. Both transcription examples read the synthetic sample
in `src/main/resources/SpringAI.mp3`. Replace it and rebuild to try another recording.

| GET request | Result |
| --- | --- |
| `/api/transcribe` | Plain text |
| `/api/transcribe-options` | English WebVTT subtitles with timestamps |
| `/api/speech?message=Hello` | Saves `output.mp3` and returns its path |
| `/api/speech-options?message=Hello` | Saves `speech-options.mp3` with the Nova voice at twice normal speed |
| `/api/image?message=Sunrise` | Base64 image from the default model |
| `/api/image-options?message=Sunrise` | One Base64 image from `gpt-image-2` |

Each speech request overwrites its MP3 in the application's working directory.
To save a generated image as a PNG, run this in PowerShell.

```powershell
$image = Invoke-RestMethod "http://localhost:8099/api/image?message=Sunrise%20over%20Muscat"
[IO.File]::WriteAllBytes("$PWD\sunrise.png", [Convert]::FromBase64String($image))
```

## Voice chat

Send a recording to `POST /api/voice-chat` as `multipart/form-data` with a file
field named `file` (up to 20 MB). In Postman, choose **Body → form-data**,
set the field type to **File**, and select an MP3 or WAV recording.

Each request starts a new conversation. The app transcribes the recording,
asks the assistant to answer in the speaker's language, and returns the spoken
reply as MP3 audio (`audio/mpeg`). All three steps use OpenAI and may incur charges.

To save the response locally, run this PowerShell command from the project root.

```powershell
curl.exe --fail-with-body -F "file=@src/main/resources/SpringAI.mp3" http://localhost:8099/api/voice-chat --output reply.mp3
```
