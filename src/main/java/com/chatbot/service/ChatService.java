package com.chatbot.service;

import com.chatbot.entity.ChatHistory;
import com.chatbot.entity.Faq;
import com.chatbot.nlp.*;
import com.chatbot.nlp.IntentDetector.Intent;
import com.chatbot.nlp.SimilarityMatcher.MatchResult;
import com.chatbot.repository.ChatHistoryRepository;
import com.chatbot.repository.FaqRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * ChatService is the main orchestrator that processes user messages
 * through the NLP pipeline and generates bot responses.
 */
@Service
public class ChatService {

    @Autowired
    private TextPreprocessor preprocessor;
    @Autowired
    private SimilarityMatcher similarityMatcher;
    @Autowired
    private SpellCorrector spellCorrector;
    @Autowired
    private SentimentAnalyzer sentimentAnalyzer;
    @Autowired
    private IntentDetector intentDetector;
    @Autowired
    private FaqRepository faqRepository;
    @Autowired
    private ChatHistoryRepository chatHistoryRepository;

    /**
     * Process a user message and generate a bot response.
     */
    public Map<String, Object> processMessage(String username, String rawMessage) {
        Map<String, Object> result = new LinkedHashMap<>();

        // Step 1: Detect sentiment
        String sentiment = sentimentAnalyzer.analyzeSentimentLabel(rawMessage);

        // Step 2: Preprocess the message
        String preprocessed = preprocessor.preprocess(rawMessage);

        // Step 3: Spell correction
        String corrected = spellCorrector.correctSentence(preprocessed);
        boolean wasCorrected = !corrected.equals(preprocessed);

        // Step 4: Detect intent
        Intent intent = intentDetector.detectIntent(corrected);

        // Step 5: Generate response
        String response;
        double confidence = 1.0;

        if (intentDetector.hasFixedResponse(intent)) {
            // Fixed-response intents (greeting, goodbye, thanks, help, unknown)
            response = intent.getDefaultResponse();
        } else {
            // FAQ-lookup intents (programming, career, college, general)
            List<Faq> allFaqs = faqRepository.findAll();
            MatchResult match = similarityMatcher.findBestMatch(corrected, allFaqs);

            if (match != null) {
                response = match.getFaq().getAnswer();
                confidence = match.getScore();

                // Add category context
                String category = match.getFaq().getCategory();
                if (confidence < 0.5) {
                    response = "I think you might be asking about **" + category + "**.\n\n" + response
                            + "\n\n_If this isn't what you meant, try rephrasing your question._";
                }
            } else {
                response = "I'm sorry, I don't have information about that yet. 🤔\n\n"
                        + "You can try:\n"
                        + "• Rephrasing your question\n"
                        + "• Asking about Programming, Career, or College topics\n"
                        + "• Type **help** to see what I can do";
                intent = Intent.UNKNOWN;
                confidence = 0.0;
            }
        }

        // Add sentiment-aware prefix for negative sentiment
        if (sentiment.equals("negative") && intent != Intent.GOODBYE) {
            response = "I sense some frustration — let me do my best to help! 💪\n\n" + response;
        } else if (sentiment.equals("positive") && intent != Intent.GREETING && intent != Intent.GOODBYE) {
            response = "Glad you're interested! 😊\n\n" + response;
        }

        // Step 6: Save to chat history
        ChatHistory history = ChatHistory.builder()
                .username(username != null ? username : "Guest")
                .message(rawMessage)
                .response(response)
                .sentiment(sentiment)
                .intent(intent.name())
                .createdAt(LocalDateTime.now())
                .build();
        chatHistoryRepository.save(history);

        // Build result
        result.put("response", response);
        result.put("intent", intent.name());
        result.put("sentiment", sentiment);
        result.put("confidence", Math.round(confidence * 100));
        result.put("corrected", wasCorrected ? corrected : null);
        result.put("timestamp", LocalDateTime.now().toString());

        return result;
    }

    /**
     * Auto-suggest FAQ questions matching a partial query.
     */
    public List<String> suggestQuestions(String partialQuery) {
        if (partialQuery == null || partialQuery.length() < 2)
            return List.of();

        String query = partialQuery.toLowerCase().trim();
        List<Faq> allFaqs = faqRepository.findAll();

        return allFaqs.stream()
                .filter(faq -> faq.getQuestion().toLowerCase().contains(query) ||
                        (faq.getKeywords() != null && faq.getKeywords().toLowerCase().contains(query)))
                .map(Faq::getQuestion)
                .limit(5)
                .collect(Collectors.toList());
    }

    /**
     * Rebuild the spell checker dictionary from all FAQ keywords.
     */
    public void rebuildDictionary() {
        List<Faq> allFaqs = faqRepository.findAll();
        List<String> allKeywords = new ArrayList<>();
        for (Faq faq : allFaqs) {
            if (faq.getKeywords() != null) {
                allKeywords.addAll(Arrays.asList(faq.getKeywords().split(",")));
            }
            // Also add words from the question itself
            allKeywords.addAll(Arrays.asList(faq.getQuestion().toLowerCase()
                    .replaceAll("[^a-zA-Z0-9\\s]", "").split("\\s+")));
        }
        spellCorrector.buildDictionary(allKeywords);
    }
}
