package com.chatbot.nlp;

import com.chatbot.entity.Faq;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import java.util.*;


/**
 * SimilarityMatcher computes similarity between user query and FAQ entries
 * using Cosine Similarity and Jaccard Similarity algorithms.
 */
@Component
public class SimilarityMatcher {

    @Autowired
    private KeywordExtractor keywordExtractor;

    private static final double SIMILARITY_THRESHOLD = 0.25;

    /**
     * Represents a matched FAQ with its similarity score.
     */
    public static class MatchResult {
        private final Faq faq;
        private final double score;

        public MatchResult(Faq faq, double score) {
            this.faq = faq;
            this.score = score;
        }

        public Faq getFaq() { return faq; }
        public double getScore() { return score; }
    }

    /**
     * Find the best matching FAQs for a user query.
     * Returns results sorted by similarity score (highest first).
     */
    public List<MatchResult> findMatches(String userQuery, List<Faq> faqs) {
        List<String> queryKeywords = keywordExtractor.extractKeywords(userQuery);

        if (queryKeywords.isEmpty()) {
            return List.of();
        }

        List<MatchResult> results = new ArrayList<>();

        for (Faq faq : faqs) {
            List<String> faqKeywords = getFaqKeywords(faq);
            if (faqKeywords.isEmpty()) continue;

            // Compute combined similarity score
            double cosine = cosineSimilarity(queryKeywords, faqKeywords);
            double jaccard = jaccardSimilarity(queryKeywords, faqKeywords);

            // Weighted average: 70% cosine + 30% jaccard
            double score = (0.7 * cosine) + (0.3 * jaccard);

            if (score >= SIMILARITY_THRESHOLD) {
                results.add(new MatchResult(faq, score));
            }
        }

        // Sort by score descending
        results.sort((a, b) -> Double.compare(b.getScore(), a.getScore()));

        return results;
    }

    /**
     * Find the single best match. Returns null if no match above threshold.
     */
    public MatchResult findBestMatch(String userQuery, List<Faq> faqs) {
        List<MatchResult> matches = findMatches(userQuery, faqs);
        return matches.isEmpty() ? null : matches.get(0);
    }

    /**
     * Get keywords from FAQ (from stored keywords field, or extract from question).
     */
    private List<String> getFaqKeywords(Faq faq) {
        if (faq.getKeywords() != null && !faq.getKeywords().isBlank()) {
            return Arrays.asList(faq.getKeywords().split(","));
        }
        return keywordExtractor.extractKeywords(faq.getQuestion());
    }

    /**
     * Cosine Similarity: measures angle between two keyword vectors.
     * Higher = more similar (0.0 to 1.0).
     */
    private double cosineSimilarity(List<String> keywords1, List<String> keywords2) {
        Set<String> allWords = new HashSet<>();
        allWords.addAll(keywords1);
        allWords.addAll(keywords2);

        Map<String, Integer> vec1 = buildFrequencyVector(keywords1);
        Map<String, Integer> vec2 = buildFrequencyVector(keywords2);

        double dotProduct = 0.0;
        double magnitude1 = 0.0;
        double magnitude2 = 0.0;

        for (String word : allWords) {
            int v1 = vec1.getOrDefault(word, 0);
            int v2 = vec2.getOrDefault(word, 0);

            dotProduct += v1 * v2;
            magnitude1 += v1 * v1;
            magnitude2 += v2 * v2;
        }

        if (magnitude1 == 0 || magnitude2 == 0) return 0.0;

        return dotProduct / (Math.sqrt(magnitude1) * Math.sqrt(magnitude2));
    }

    /**
     * Jaccard Similarity: |intersection| / |union| of keyword sets.
     * Higher = more similar (0.0 to 1.0).
     */
    private double jaccardSimilarity(List<String> keywords1, List<String> keywords2) {
        Set<String> set1 = new HashSet<>(keywords1);
        Set<String> set2 = new HashSet<>(keywords2);

        Set<String> intersection = new HashSet<>(set1);
        intersection.retainAll(set2);

        Set<String> union = new HashSet<>(set1);
        union.addAll(set2);

        if (union.isEmpty()) return 0.0;

        return (double) intersection.size() / union.size();
    }

    /**
     * Build word frequency map from token list.
     */
    private Map<String, Integer> buildFrequencyVector(List<String> tokens) {
        Map<String, Integer> freq = new HashMap<>();
        for (String token : tokens) {
            freq.merge(token, 1, Integer::sum);
        }
        return freq;
    }
}
