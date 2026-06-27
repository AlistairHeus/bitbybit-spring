# Migration Plan: Non-ASR Functionality to Spring Boot

The goal of this plan is to relocate the reading session data collection (currently handled by the Python FastAPI server using SQLite) to the Spring Boot backend. 

Currently, the Python endpoint `POST /api/collect-reading-data` accepts an audio file and a JSON payload containing session metadata (including per-item timestamps) and saves them to local storage and a SQLite database. We will recreate this workflow in Spring Boot.

## Proposed Changes

### 1. Domain Entities (JPA)
Create new JPA entities in the Spring Boot backend to map the SQLite structure to your primary database (e.g., PostgreSQL/MySQL):
- **`ReadingSession`**: Represents the overall session (fields: `id`, `sessionId`, `timestamp`, `language`, `taskType`, `audioFormat`, `audioSavedPath`, etc.).
- **`ReadingSessionItem`**: Represents the individual items read during the session (fields: `id`, `textItem`, `startTimeUs`, `endTimeUs`). Include a `@ManyToOne` relationship to `ReadingSession`.

### 2. Data Transfer Objects (DTOs)
- Create a `SessionDataRequest` DTO that strictly matches the existing Python `SessionDataSchema`. This ensures the Flutter and React clients won't need their JSON payload structures changed.

### 3. File Storage Service
- Implement an `AudioStorageService` in Spring Boot.
- This service will take a `MultipartFile`, generate a unique filename (e.g., using the `sessionId`), and save it to the local filesystem (e.g., `./storage/audios/`) or an S3-compatible object store.

### 4. API Controller
- Create a new `@RestController` with a `POST /api/collect-reading-data` endpoint.
- Use `@RequestPart("audio") MultipartFile audio` and `@RequestPart("session_data") String sessionDataJson` to accept the exact same `multipart/form-data` format currently sent to the Python server.

### 5. Client Configuration Updates
- **Flutter App**: Update the endpoint URL used in the API call for syncing reading data so it points to the Spring Server (`:8080`) rather than the Python Server (`:8000`).
- **React Client**: Update any corresponding fetch URLs from the ASR/Python base URL to the Spring base URL.

## User Review Required
- Does this high-level division of the migration match what you're looking for? 
- For the file storage, would you like to keep it as local disk storage (`./storage/audios/`), or should we plan for cloud storage (S3) immediately?

## Verification Plan
- Once the backend changes are implemented, we will submit a test reading session from the Flutter app.
- We will verify that the Spring Boot server successfully receives the request, writes the `.wav` file to disk, and persists the session data and items into its database.


# Migrate ReadRight Client to URL-Based Routing & Session Replay

We are refactoring the single-page stateful routing in `readright-client` into individual URL routes using `react-router-dom`. We will also introduce session attempt badges on content items that link directly to filtered session views, and create a rich, interactive Session Detail Replay page featuring audio synchronized highlighting.

## **Server API Requests Required**
As mentioned in your request, we need the Spring server (`http://localhost:8080`) to expose specific endpoints and fields to fully support attempt counts, filtering, and audio playback. Please add/update the following functionality on the server:

1. **Associate Content ID with Sessions**: When `POST /api/collect-reading-data` receives session uploads, accept and store a `contentId` (or `passageId`) string field linking the session to the reading content item (e.g., `"hindi-word-assessment"`).
2. **Attempt Counts on Reading Contents**: When querying `GET /api/reading-contents`, include an `attemptCount` (or `totalSessions`) integer property on each `ReadingContent` object representing the total number of collected sessions for that content item.
3. **Filter Sessions by Content ID**: Update `GET /api/collect-reading-data` to accept an optional query parameter `?contentId={id}` (or `?passageId={id}`) to return only sessions associated with that specific content item. Also ensure each returned session object includes `contentId`.
4. **Serve Recorded Session Audio**: Expose a GET endpoint to retrieve the recorded WAV audio file for a session, for example `GET /api/collect-reading-data/{sessionId}/audio` or `GET /storage/sessions/{filename}` returning `audio/wav`.

[!NOTE]
While the backend updates are being added, our frontend code will implement resilient fallbacks (e.g., matching by type/language or showing 0 attempts if undefined) so the application remains functional and ready to consume the new fields as soon as they are live.