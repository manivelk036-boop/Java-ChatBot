package com.chatbot.nlp;

import org.springframework.stereotype.Component;
import java.util.*;
import java.util.regex.Pattern;

/**
 * IntentDetector classifies user messages into predefined intents
 * using keyword groups and pattern matching.
 */
@Component
public class IntentDetector {

    public enum Intent {
        GREETING("Hello! 👋 How can I help you today?"),
        GOODBYE("Goodbye! Have a great day! 🌟"),
        THANKS("You're welcome! Happy to help! 😊"),
        PROGRAMMING(""),     // Answered by FAQ
        CAREER(""),          // Answered by FAQ
        COLLEGE(""),         // Answered by FAQ
        GENERAL(""),         // Answered by FAQ
        HELP("I can help you with:\n• Programming questions (Java, Python, SQL, etc.)\n• Career advice (Placements, Interviews, Resumes)\n• College information (Timings, Faculty, Events)\n\nJust type your question! 😊"),
        UNKNOWN("I'm not sure I understand. Could you rephrase your question? 🤔");

        private final String defaultResponse;

        Intent(String defaultResponse) {
            this.defaultResponse = defaultResponse;
        }

        public String getDefaultResponse() {
            return defaultResponse;
        }
    }

    // Keyword → Intent mapping
    private static final Map<Intent, Set<String>> INTENT_KEYWORDS = new LinkedHashMap<>();
    // Pattern → Intent mapping for regex-based detection
    private static final Map<Intent, List<Pattern>> INTENT_PATTERNS = new LinkedHashMap<>();

    static {
        // Greeting keywords
        INTENT_KEYWORDS.put(Intent.GREETING, Set.of(
            "hello", "hi", "hey", "greetings", "morning", "afternoon",
            "evening", "sup", "howdy", "hola", "namaste"
        ));

        // Goodbye keywords
        INTENT_KEYWORDS.put(Intent.GOODBYE, Set.of(
            "bye", "goodbye", "exit", "quit", "leave", "later",
            "cya", "farewell", "goodnight", "night"
        ));

        // Thanks keywords
        INTENT_KEYWORDS.put(Intent.THANKS, Set.of(
            "thanks", "thank", "thankyou", "appreciate", "grateful", "thx", "ty"
        ));

        // Help keywords
        INTENT_KEYWORDS.put(Intent.HELP, Set.of(
            "help", "assist", "support", "guide", "options", "menu"
        ));

        // Programming keywords
        INTENT_KEYWORDS.put(Intent.PROGRAMMING, Set.of(
            "java", "python", "sql", "react", "javascript", "html", "css",
            "spring", "boot", "programming", "coding", "code", "algorithm",
            "data", "structure", "oops", "oop", "inheritance", "polymorphism",
            "encapsulation", "abstraction", "array", "list", "loop", "function",
            "method", "class", "object", "variable", "compiler", "api",
            "database", "framework", "library", "debug", "software",
            "frontend", "backend", "fullstack", "web", "app", "application",
            "mysql", "mongodb", "node", "angular", "vue", "typescript",
            "git", "github", "rest", "microservice", "cloud", "docker",
            "kubernetes", "devops", "agile", "scrum"
        ));

        // Career keywords
        INTENT_KEYWORDS.put(Intent.CAREER, Set.of(
            "placement", "placements", "interview", "resume", "internship",
            "job", "career", "salary", "company", "hire", "hiring",
            "aptitude", "skill", "skills", "dsa", "competitive",
            "preparation", "prepare", "practice", "opportunity",
            "certificate", "certification", "linkedin", "portfolio",
            "experience", "fresher", "graduate", "offer", "package",
            "ctc", "lpa", "recruitment", "campus"
        ));

        // College keywords
        INTENT_KEYWORDS.put(Intent.COLLEGE, Set.of(
            "college", "university", "campus", "timing", "timings",
            "faculty", "professor", "teacher", "department", "course",
            "semester", "exam", "examination", "syllabus", "attendance",
            "hostel", "library", "lab", "event", "fest", "club",
            "admission", "fee", "scholarship", "result", "grade",
            "cgpa", "sgpa", "marks", "schedule", "timetable"
        ));

        // Regex patterns for more nuanced detection
        INTENT_PATTERNS.put(Intent.GREETING, List.of(
            Pattern.compile("^(hi|hey|hello|good\\s*(morning|afternoon|evening))\\b.*", Pattern.CASE_INSENSITIVE),
            Pattern.compile("^how\\s+are\\s+you.*", Pattern.CASE_INSENSITIVE)
        ));

        INTENT_PATTERNS.put(Intent.GOODBYE, List.of(
            Pattern.compile("^(bye|goodbye|see\\s+you|good\\s*night)\\b.*", Pattern.CASE_INSENSITIVE)
        ));

        INTENT_PATTERNS.put(Intent.HELP, List.of(
            Pattern.compile("^(what\\s+can\\s+you\\s+do|help\\s+me|show\\s+menu).*", Pattern.CASE_INSENSITIVE)
        ));
    }

    /**
     * Detect the primary intent of a user message.
     */
    public Intent detectIntent(String message) {
        if (message == null || message.isBlank()) return Intent.UNKNOWN;

        String cleaned = message.toLowerCase().trim();

        // 1. Check regex patterns first (for precise matches like "good morning")
        for (Map.Entry<Intent, List<Pattern>> entry : INTENT_PATTERNS.entrySet()) {
            for (Pattern pattern : entry.getValue()) {
                if (pattern.matcher(cleaned).matches()) {
                    return entry.getKey();
                }
            }
        }

        // 2. Tokenize and check keyword matches
        String[] words = cleaned.replaceAll("[^a-zA-Z0-9\\s]", "").split("\\s+");
        Map<Intent, Integer> scores = new LinkedHashMap<>();

        for (String word : words) {
            for (Map.Entry<Intent, Set<String>> entry : INTENT_KEYWORDS.entrySet()) {
                if (entry.getValue().contains(word)) {
                    scores.merge(entry.getKey(), 1, Integer::sum);
                }
            }
        }

        if (scores.isEmpty()) return Intent.UNKNOWN;

        // 3. Handle short messages — if only greeting/goodbye keywords, return that
        if (words.length <= 3) {
            for (Intent priority : List.of(Intent.GREETING, Intent.GOODBYE, Intent.THANKS, Intent.HELP)) {
                if (scores.containsKey(priority)) {
                    return priority;
                }
            }
        }

        // 4. Return intent with highest keyword match count
        return scores.entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey)
                .orElse(Intent.UNKNOWN);
    }

    /**
     * Check if the detected intent has a fixed response
     * (greeting, goodbye, thanks, help) or needs FAQ lookup.
     */
    public boolean hasFixedResponse(Intent intent) {
        return intent == Intent.GREETING || intent == Intent.GOODBYE ||
               intent == Intent.THANKS || intent == Intent.HELP ||
               intent == Intent.UNKNOWN;
    }
}
