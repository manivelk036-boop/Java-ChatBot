package com.chatbot.service;

import com.chatbot.entity.Faq;
import com.chatbot.nlp.KeywordExtractor;
import com.chatbot.repository.FaqRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

/**
 * FaqService handles CRUD operations for FAQs
 * and auto-generates NLP keywords on create/update.
 */
@Service
public class FaqService {

    @Autowired
    private FaqRepository faqRepository;

    @Autowired
    private KeywordExtractor keywordExtractor;

    @Autowired
    private ChatService chatService;

    /**
     * Get all FAQs.
     */
    public List<Faq> getAllFaqs() {
        return faqRepository.findAll();
    }

    /**
     * Get FAQ by ID.
     */
    public Optional<Faq> getFaqById(Long id) {
        return faqRepository.findById(id);
    }

    /**
     * Get FAQs by category.
     */
    public List<Faq> getFaqsByCategory(String category) {
        return faqRepository.findByCategory(category);
    }

    /**
     * Get all distinct categories.
     */
    public List<String> getAllCategories() {
        return faqRepository.findAllCategories();
    }

    /**
     * Add a new FAQ. Auto-generates keywords from the question.
     */
    public Faq addFaq(Faq faq) {
        // Auto-generate keywords from question + answer
        String keywords = keywordExtractor.extractKeywordsAsString(
            faq.getQuestion() + " " + faq.getAnswer()
        );
        faq.setKeywords(keywords);

        Faq saved = faqRepository.save(faq);

        // Rebuild spell checker dictionary
        chatService.rebuildDictionary();

        return saved;
    }

    /**
     * Update an existing FAQ. Re-generates keywords.
     */
    public Faq updateFaq(Long id, Faq updated) {
        return faqRepository.findById(id).map(faq -> {
            faq.setQuestion(updated.getQuestion());
            faq.setAnswer(updated.getAnswer());
            faq.setCategory(updated.getCategory());

            // Re-generate keywords
            String keywords = keywordExtractor.extractKeywordsAsString(
                faq.getQuestion() + " " + faq.getAnswer()
            );
            faq.setKeywords(keywords);

            Faq saved = faqRepository.save(faq);

            // Rebuild spell checker dictionary
            chatService.rebuildDictionary();

            return saved;
        }).orElseThrow(() -> new RuntimeException("FAQ not found with id: " + id));
    }

    /**
     * Delete a FAQ by ID.
     */
    public void deleteFaq(Long id) {
        faqRepository.deleteById(id);
        chatService.rebuildDictionary();
    }

    /**
     * Reprocess all FAQs — regenerate keywords for every entry.
     * Use this as the "Train Bot" function.
     */
    public void retrainAll() {
        List<Faq> allFaqs = faqRepository.findAll();
        for (Faq faq : allFaqs) {
            String keywords = keywordExtractor.extractKeywordsAsString(
                faq.getQuestion() + " " + faq.getAnswer()
            );
            faq.setKeywords(keywords);
            faqRepository.save(faq);
        }
        chatService.rebuildDictionary();
    }

    /**
     * Search FAQs by keyword in questions.
     */
    public List<Faq> searchFaqs(String keyword) {
        return faqRepository.searchByQuestion(keyword);
    }
}
