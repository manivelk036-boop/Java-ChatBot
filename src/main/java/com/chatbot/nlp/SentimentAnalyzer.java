package com.chatbot.nlp;

import org.springframework.stereotype.Component;
import java.util.*;

/**
 * SentimentAnalyzer performs lexicon-based sentiment analysis.
 * Classifies text as POSITIVE, NEGATIVE, or NEUTRAL based on
 * curated word polarity scores.
 */
@Component
public class SentimentAnalyzer {

    public enum Sentiment {
        POSITIVE, NEGATIVE, NEUTRAL
    }

    // Positive words with polarity scores
    private static final Map<String, Double> POSITIVE_WORDS = Map.ofEntries(
        Map.entry("good", 1.0), Map.entry("great", 1.5), Map.entry("excellent", 2.0),
        Map.entry("amazing", 2.0), Map.entry("wonderful", 2.0), Map.entry("fantastic", 2.0),
        Map.entry("awesome", 1.5), Map.entry("best", 2.0), Map.entry("love", 2.0),
        Map.entry("happy", 1.5), Map.entry("perfect", 2.0), Map.entry("brilliant", 2.0),
        Map.entry("helpful", 1.5), Map.entry("useful", 1.0), Map.entry("nice", 1.0),
        Map.entry("thank", 1.5), Map.entry("thanks", 1.5), Map.entry("appreciate", 1.5),
        Map.entry("interesting", 1.0), Map.entry("enjoy", 1.5), Map.entry("easy", 1.0),
        Map.entry("fun", 1.0), Map.entry("cool", 1.0), Map.entry("super", 1.5),
        Map.entry("beautiful", 1.5), Map.entry("impressive", 1.5), Map.entry("outstanding", 2.0),
        Map.entry("recommend", 1.0), Map.entry("like", 0.5), Map.entry("well", 0.5),
        Map.entry("better", 1.0), Map.entry("improved", 1.0), Map.entry("fast", 1.0),
        Map.entry("clear", 1.0), Map.entry("simple", 0.5), Map.entry("smart", 1.0),
        Map.entry("strong", 1.0), Map.entry("reliable", 1.0), Map.entry("efficient", 1.0),
        Map.entry("powerful", 1.5), Map.entry("innovative", 1.5)
    );

    // Negative words with polarity scores
    private static final Map<String, Double> NEGATIVE_WORDS = Map.ofEntries(
        Map.entry("bad", -1.0), Map.entry("terrible", -2.0), Map.entry("horrible", -2.0),
        Map.entry("awful", -2.0), Map.entry("worst", -2.0), Map.entry("hate", -2.0),
        Map.entry("poor", -1.5), Map.entry("disappointing", -1.5), Map.entry("frustrated", -1.5),
        Map.entry("annoying", -1.5), Map.entry("boring", -1.0), Map.entry("useless", -2.0),
        Map.entry("difficult", -1.0), Map.entry("hard", -0.5), Map.entry("slow", -1.0),
        Map.entry("broken", -2.0), Map.entry("wrong", -1.5), Map.entry("error", -1.0),
        Map.entry("fail", -1.5), Map.entry("failed", -1.5), Map.entry("failure", -1.5),
        Map.entry("problem", -1.0), Map.entry("issue", -1.0), Map.entry("bug", -1.0),
        Map.entry("ugly", -1.5), Map.entry("confusing", -1.0), Map.entry("confused", -1.0),
        Map.entry("complex", -0.5), Map.entry("crash", -2.0), Map.entry("stuck", -1.0),
        Map.entry("waste", -1.5), Map.entry("worse", -1.5), Map.entry("sorry", -0.5),
        Map.entry("sad", -1.0), Map.entry("angry", -1.5), Map.entry("unhappy", -1.5),
        Map.entry("uncomfortable", -1.0), Map.entry("unable", -1.0), Map.entry("impossible", -1.5),
        Map.entry("never", -1.0), Map.entry("nothing", -0.5)
    );

    // Negation words that flip sentiment
    private static final Set<String> NEGATION_WORDS = Set.of(
        "not", "no", "never", "neither", "nobody", "nothing",
        "nowhere", "nor", "cannot", "without", "hardly", "barely"
    );

    /**
     * Analyze sentiment of the given text.
     */
    public Sentiment analyze(String text) {
        if (text == null || text.isBlank()) return Sentiment.NEUTRAL;

        String[] words = text.toLowerCase().replaceAll("[^a-zA-Z\\s]", "").split("\\s+");
        double score = 0.0;
        boolean negated = false;

        for (String word : words) {
            if (NEGATION_WORDS.contains(word)) {
                negated = true;
                continue;
            }

            double wordScore = 0.0;
            if (POSITIVE_WORDS.containsKey(word)) {
                wordScore = POSITIVE_WORDS.get(word);
            } else if (NEGATIVE_WORDS.containsKey(word)) {
                wordScore = NEGATIVE_WORDS.get(word);
            }

            if (negated && wordScore != 0) {
                wordScore = -wordScore * 0.5; // Flip but dampen
                negated = false;
            }

            score += wordScore;
        }

        if (score > 0.5) return Sentiment.POSITIVE;
        if (score < -0.5) return Sentiment.NEGATIVE;
        return Sentiment.NEUTRAL;
    }

    /**
     * Get sentiment as a display string.
     */
    public String analyzeSentimentLabel(String text) {
        return analyze(text).name().toLowerCase();
    }
}
