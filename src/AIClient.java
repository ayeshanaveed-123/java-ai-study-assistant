import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
public class AIClient {
    private static final String BASE_URL =
            "https://generativelanguage.googleapis.com/v1beta/models/gemini-flash-lite-latest:generateContent";
    private final String apiKey;
    private final HttpClient httpClient;
    public AIClient(String apiKey) {
        this.apiKey = apiKey;
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(15))
                .build();
    }
    public String askGemini(String jsonPayload) {
        if (apiKey == null || apiKey.isBlank()) {
            return "Error: GEMINI_API_KEY is missing. Set it as an environment variable first.";
        }
        URI endpoint = URI.create(BASE_URL + "?key=" + apiKey);
        HttpRequest request = HttpRequest.newBuilder()
                .uri(endpoint)
                .timeout(Duration.ofSeconds(30))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(jsonPayload))
                .build();
        int maxRetries = 3;
        long backoffMillis = 1000L;

        for (int attempt = 1; attempt <= maxRetries; attempt++) {
            try {
                HttpResponse<String> response =
                        httpClient.send(request, HttpResponse.BodyHandlers.ofString());

                int status = response.statusCode();
                if (status == 200) {
                    return extractTextFromResponse(response.body());
                }

                if ((status == 503 || status == 429) && attempt < maxRetries) {
                    Thread.sleep(backoffMillis);
                    backoffMillis *= 2;
                    continue;
                }

                return "API Error (HTTP " + status + "): " + response.body();
            } catch (IOException e) {
                if (attempt < maxRetries) {
                    try {
                        Thread.sleep(backoffMillis);
                        backoffMillis *= 2;
                        continue;
                    } catch (InterruptedException ie) {
                        Thread.currentThread().interrupt();
                        return "Request interrupted: " + ie.getMessage();
                    }
                }
                return "Network error: Please check your internet connection (" + e.getMessage() + ")";
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return "Request interrupted: " + e.getMessage();
            }
        }

        return "Request failed after retries.";

    }private String extractTextFromResponse(String jsonResponse) {
        if (jsonResponse == null || jsonResponse.isBlank()) {
            return "";
        }
        int candidatesIdx = jsonResponse.indexOf("\"candidates\"");
        int searchStart = candidatesIdx >= 0 ? candidatesIdx : 0;
        int textKeyIdx = jsonResponse.indexOf("\"text\"", searchStart);
        if (textKeyIdx < 0) {
            return jsonResponse;
        }
        int colonIdx = jsonResponse.indexOf(':', textKeyIdx + 6);
        if (colonIdx < 0) {
            return jsonResponse;
        }
        int quoteStart = jsonResponse.indexOf('"', colonIdx + 1);
        if (quoteStart < 0) {
            return jsonResponse;
        }
        StringBuilder extracted = new StringBuilder();
        boolean escaping = false;
        for (int i = quoteStart + 1; i < jsonResponse.length(); i++) {
            char c = jsonResponse.charAt(i);
            if (escaping) {
                switch (c) {
                    case 'n' -> extracted.append('\n');
                    case 'r' -> extracted.append('\r');
                    case 't' -> extracted.append('\t');
                    case '"' -> extracted.append('"');
                    case '\\' -> extracted.append('\\');
                    case 'u' -> {
                        if (i + 4 < jsonResponse.length()) {
                            String hex = jsonResponse.substring(i + 1, i + 5);
                            extracted.append((char) Integer.parseInt(hex, 16));
                            i += 4;
                        }
                    }
                    default -> extracted.append(c);
                }
                escaping = false;
            } else if (c == '\\') {
                escaping = true;
            } else if (c == '"') {
                break;
            } else {
                extracted.append(c);
            }
        }
        return cleanMarkdown(extracted.toString());
    }
    private String cleanMarkdown(String text) {
        if (text == null || text.isBlank()) {
            return "";
        }
        return text
                .replace("**", "")
                .replace("`", "")
                .replaceAll("(?m)^\\s*\\*\\s+", "- ")
                .trim();
    }
}

