package com.chatbot.nlp;

import org.springframework.stereotype.Component;

/**
 * TextPreprocessor handles initial text cleaning:
 * - Lowercase conversion
 * - Punctuation removal
 * - Whitespace normalization
 * - Contraction expansion
 */
@Component
public class TextPreprocessor {

    /**
     * Full preprocessing pipeline.
     */
    public String preprocess(String text) {
        if (text == null || text.isBlank()) return "";

        text = text.toLowerCase().trim();
        text = expandContractions(text);
        text = removePunctuation(text);
        text = normalizeWhitespace(text);

        return text;
    }

    /**
     * Convert common contractions to full forms.
     */
    private String expandContractions(String text) {
        text = text.replace("don't", "do not");
        text = text.replace("doesn't", "does not");
        text = text.replace("didn't", "did not");
        text = text.replace("won't", "will not");
        text = text.replace("can't", "cannot");
        text = text.replace("couldn't", "could not");
        text = text.replace("shouldn't", "should not");
        text = text.replace("wouldn't", "would not");
        text = text.replace("isn't", "is not");
        text = text.replace("aren't", "are not");
        text = text.replace("wasn't", "was not");
        text = text.replace("weren't", "were not");
        text = text.replace("haven't", "have not");
        text = text.replace("hasn't", "has not");
        text = text.replace("hadn't", "had not");
        text = text.replace("i'm", "i am");
        text = text.replace("you're", "you are");
        text = text.replace("they're", "they are");
        text = text.replace("we're", "we are");
        text = text.replace("it's", "it is");
        text = text.replace("what's", "what is");
        text = text.replace("that's", "that is");
        text = text.replace("there's", "there is");
        text = text.replace("i've", "i have");
        text = text.replace("you've", "you have");
        text = text.replace("we've", "we have");
        text = text.replace("they've", "they have");
        text = text.replace("i'll", "i will");
        text = text.replace("you'll", "you will");
        text = text.replace("he'll", "he will");
        text = text.replace("she'll", "she will");
        text = text.replace("we'll", "we will");
        text = text.replace("they'll", "they will");
        text = text.replace("i'd", "i would");
        text = text.replace("you'd", "you would");
        text = text.replace("he'd", "he would");
        text = text.replace("she'd", "she would");
        text = text.replace("we'd", "we would");
        text = text.replace("they'd", "they would");
        return text;
    }

    /**
     * Remove all punctuation characters.
     */
    private String removePunctuation(String text) {
        return text.replaceAll("[^a-zA-Z0-9\\s]", " ");
    }

    /**
     * Normalize multiple spaces to single space.
     */
    private String normalizeWhitespace(String text) {
        return text.replaceAll("\\s+", " ").trim();
    }
}
