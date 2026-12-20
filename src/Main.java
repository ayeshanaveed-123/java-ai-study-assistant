import java.util.Scanner;
public class Main {
    public static void main(String[] args) {
        String apiKey = System.getenv("GEMINI_API_KEY");
        PromptBuilder promptBuilder = new PromptBuilder("BSCS Student");
        AIClient aiClient = new AIClient(apiKey);
        try (Scanner scanner = new Scanner(System.in)) {
            while (true) {
                System.out.print("\nEnter a CS topic to study (or 'exit'): ");
                String topic = scanner.nextLine().trim();
                if (topic.equalsIgnoreCase("exit")) {
                    break;
                }
                if (topic.isBlank()) {
                    System.out.println("Please enter a valid topic.");
                    continue;
                }

                System.out.println("Mode: 1) Explain  2) Short Notes  3) MCQs  4) Viva");
                System.out.print("Choice (1-4): ");
                String choice = scanner.nextLine().trim();

                PromptBuilder.StudyMode mode = switch (choice) {
                    case "2" -> PromptBuilder.StudyMode.SHORT_NOTES;
                    case "3" -> PromptBuilder.StudyMode.MCQS;
                    case "4" -> PromptBuilder.StudyMode.VIVA;
                    default -> PromptBuilder.StudyMode.EXPLAIN;
                };

                String prompt = promptBuilder.buildPrompt(topic, mode);
                String payload = promptBuilder.toJsonPayload(prompt);
                System.out.println("\nAsking Gemini...\n");
                String answer = aiClient.askGemini(payload);
                System.out.println(answer);
            }
        }
    }
}
