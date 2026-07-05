package com.chatbot.nlp;

import org.springframework.stereotype.Component;
import java.util.*;

/**
 * SpellCorrector uses Levenshtein distance to suggest corrections
 * for misspelled words based on a known dictionary.
 */
@Component
public class SpellCorrector {

    private Set<String> dictionary = new HashSet<>();

    /**
     * Build dictionary from FAQ keywords.
     * Call this whenever FAQs are updated.
     */
    public void buildDictionary(List<String> words) {
        dictionary.clear();
        for (String word : words) {
            dictionary.add(word.toLowerCase().trim());
        }
    }

    /**
     * Add words to the existing dictionary.
     */
    public void addToDictionary(List<String> words) {
        for (String word : words) {
            dictionary.add(word.toLowerCase().trim());
        }
    }

    /**
     * Correct a single word. Returns the closest dictionary match
     * if the edit distance is <= 2, otherwise returns the original word.
     */
    public String correctWord(String word) {
        if (word == null || word.isBlank()) return word;

        String lowerWord = word.toLowerCase();

        // If word is already in dictionary, no correction needed
        if (dictionary.contains(lowerWord)) return lowerWord;

        String bestMatch = null;
        int bestDistance = Integer.MAX_VALUE;

        for (String dictWord : dictionary) {
            int distance = levenshteinDistance(lowerWord, dictWord);
            if (distance < bestDistance && distance <= 2) {
                bestDistance = distance;
                bestMatch = dictWord;
            }
        }

        return bestMatch != null ? bestMatch : lowerWord;
    }

    /**
     * Correct all words in a sentence.
     */
    public String correctSentence(String sentence) {
        if (sentence == null || sentence.isBlank()) return sentence;

        String[] words = sentence.split("\\s+");
        StringBuilder corrected = new StringBuilder();

        for (int i = 0; i < words.length; i++) {
            if (i > 0) corrected.append(" ");
            corrected.append(correctWord(words[i]));
        }

        return corrected.toString();
    }

    /**
     * Compute Levenshtein (edit) distance between two strings.
     * This measures the minimum number of single-character edits
     * (insertions, deletions, substitutions) to transform one string into another.
     */
    private int levenshteinDistance(String s1, String s2) {
        int len1 = s1.length();
        int len2 = s2.length();
        int[][] dp = new int[len1 + 1][len2 + 1];

        for (int i = 0; i <= len1; i++) dp[i][0] = i;
        for (int j = 0; j <= len2; j++) dp[0][j] = j;

        for (int i = 1; i <= len1; i++) {
            for (int j = 1; j <= len2; j++) {
                int cost = (s1.charAt(i - 1) == s2.charAt(j - 1)) ? 0 : 1;
                dp[i][j] = Math.min(
                    Math.min(dp[i - 1][j] + 1, dp[i][j - 1] + 1),
                    dp[i - 1][j - 1] + cost
                );
            }
        }

        return dp[len1][len2];
    }
}
