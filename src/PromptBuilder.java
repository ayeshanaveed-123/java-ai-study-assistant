public class PromptBuilder {
        private final String audience;
        public PromptBuilder(String audience) {
            this.audience = audience;
        }
        public String buildStudyPrompt(String topic) {
            String cleanTopic = topic.trim();
            return "Explain '" + cleanTopic + "' in 5 short, easy bullet points for a "
                    + audience + " student. Include one quick real-world example.";
        }
        public String toJsonPayload(String prompt) {
            String escaped = escapeJson(prompt);
            return "{\"contents\":[{\"parts\":[{\"text\":\"" + escaped + "\"}]}]}";
        }
        private String escapeJson(String text) {
            return text
                    .replace("\\", "\\\\")
                    .replace("\"", "\\\"")
                    .replace("\n", "\\n")
                    .replace("\r", "");
        }
    public enum StudyMode {
        EXPLAIN,
        SHORT_NOTES,
        MCQS,
        VIVA
    }

    public String buildPrompt(String topic, StudyMode mode) {
        return switch (mode) {
            case EXPLAIN -> "Explain " + topic + " clearly for a 3rd-semester BSCS student.";
            case SHORT_NOTES -> "Create concise exam revision notes and key definitions for: " + topic;
            case MCQS -> "Generate 5 multiple-choice questions with answers and brief explanations on: " + topic;
            case VIVA -> "List 5 tough oral viva questions with concise model answers on: " + topic;
        };
    }

}


