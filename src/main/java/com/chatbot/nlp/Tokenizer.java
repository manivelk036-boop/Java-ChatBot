package com.chatbot.nlp;

import org.springframework.stereotype.Component;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Tokenizer splits preprocessed text into individual word tokens.
 */
@Component
public class Tokenizer {

    /**
     * Split text into a list of non-empty word tokens.
     */
    public List<String> tokenize(String text) {
        if (text == null || text.isBlank()) {
            return List.of();
        }
        return Arrays.stream(text.split("\\s+"))
                .filter(token -> !token.isBlank())
                .collect(Collectors.toList());
    }

    /**
     * Tokenize and return as array.
     */
    public String[] tokenizeToArray(String text) {
        return tokenize(text).toArray(new String[0]);
    }
}
