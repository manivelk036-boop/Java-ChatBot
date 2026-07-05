package com.chatbot.nlp;

import org.springframework.stereotype.Component;
import java.util.*;
import java.util.stream.Collectors;

/**
 * StopWordRemover filters out common English stop words
 * that do not contribute to meaning (e.g., "the", "is", "at").
 */
@Component
public class StopWordRemover {

    private static final Set<String> STOP_WORDS = new HashSet<>(Arrays.asList(
        "a", "an", "the", "and", "or", "but", "in", "on", "at", "to", "for",
        "of", "with", "by", "from", "as", "is", "was", "are", "were", "been",
        "be", "have", "has", "had", "do", "does", "did", "will", "would",
        "could", "should", "may", "might", "shall", "can", "need", "dare",
        "ought", "used", "it", "its", "i", "me", "my", "myself", "we", "our",
        "ours", "ourselves", "you", "your", "yours", "yourself", "yourselves",
        "he", "him", "his", "himself", "she", "her", "hers", "herself",
        "they", "them", "their", "theirs", "themselves", "what", "which",
        "who", "whom", "this", "that", "these", "those", "am", "being",
        "having", "doing", "would", "could", "should", "might", "must",
        "shall", "not", "no", "nor", "only", "own", "same", "so", "than",
        "too", "very", "just", "because", "if", "when", "where", "how",
        "all", "both", "each", "few", "more", "most", "other", "some",
        "such", "into", "through", "during", "before", "after", "above",
        "below", "between", "out", "off", "over", "under", "again",
        "further", "then", "once", "here", "there", "why", "about",
        "up", "down", "any", "every", "also", "tell", "me", "please",
        "give", "know", "about", "explain", "describe", "define",
        "meaning", "means", "want", "like", "get", "got", "let",
        "make", "made", "come", "go", "take", "see", "look", "find",
        "think", "say", "said", "thing", "things", "something"
    ));

    /**
     * Remove stop words from a list of tokens.
     */
    public List<String> removeStopWords(List<String> tokens) {
        return tokens.stream()
                .filter(token -> !STOP_WORDS.contains(token.toLowerCase()))
                .filter(token -> token.length() > 1) // Remove single chars
                .collect(Collectors.toList());
    }

    /**
     * Check if a word is a stop word.
     */
    public boolean isStopWord(String word) {
        return STOP_WORDS.contains(word.toLowerCase());
    }
}
