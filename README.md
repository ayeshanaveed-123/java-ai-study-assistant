# Java AI Study Assistant

A zero-dependency CLI study assistant built with **JDK 27** and `java.net.http.HttpClient` for BSCS coursework.

## Project Structure
- `src/Main.java` — Interactive `Scanner` loop for multi-turn study sessions
- `src/PromptBuilder.java` — Study mode prompts (`EXPLAIN`, `SHORT_NOTES`, `MCQS`, `VIVA`) and JSON payload formatting
- `src/AIClient.java` — Gemini API client with exponential backoff retry (`429`/`503`) and console Markdown cleanup

## Setup & Run
1. Set your API key in the `GEMINI_API_KEY` environment variable (never hardcode it).
2. Open the project in IntelliJ IDEA with JDK 27.
3. Run `Main`.
