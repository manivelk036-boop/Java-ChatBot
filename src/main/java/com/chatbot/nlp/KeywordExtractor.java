package com.chatbot.nlp;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import java.util.List;

/**
 * KeywordExtractor combines preprocessing, tokenization, and stop-word removal
 * to extract meaningful keywords from text.
 */
@Component
public class KeywordExtractor {

    @Autowired
    private TextPreprocessor preprocessor;

    @Autowired
    private Tokenizer tokenizer;

    @Autowired
    private StopWordRemover stopWordRemover;

    /**
     * Extract keywords from raw text.
     * Pipeline: preprocess → tokenize → remove stop words
     */
    public List<String> extractKeywords(String text) {
        String preprocessed = preprocessor.preprocess(text);
        List<String> tokens = tokenizer.tokenize(preprocessed);
        return stopWordRemover.removeStopWords(tokens);
    }

    /**
     * Extract keywords and return as comma-separated string.
     * Used for storing in the FAQ keywords column.
     */
    public String extractKeywordsAsString(String text) {
        List<String> keywords = extractKeywords(text);
        return String.join(",", keywords);
    }
}
