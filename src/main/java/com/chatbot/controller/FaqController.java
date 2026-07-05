package com.chatbot.controller;

import com.chatbot.entity.Faq;
import com.chatbot.service.FaqService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * FaqController handles FAQ CRUD operations.
 */
@RestController
@RequestMapping("/api/faq")
@CrossOrigin(origins = "*")
public class FaqController {

    @Autowired
    private FaqService faqService;

    /**
     * Get all FAQs.
     * GET /api/faq
     */
    @GetMapping
    public ResponseEntity<List<Faq>> getAllFaqs() {
        return ResponseEntity.ok(faqService.getAllFaqs());
    }

    /**
     * Get FAQ by ID.
     * GET /api/faq/{id}
     */
    @GetMapping("/{id}")
    public ResponseEntity<Faq> getFaqById(@PathVariable Long id) {
        return faqService.getFaqById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    /**
     * Get FAQs by category.
     * GET /api/faq/category/{category}
     */
    @GetMapping("/category/{category}")
    public ResponseEntity<List<Faq>> getFaqsByCategory(@PathVariable String category) {
        return ResponseEntity.ok(faqService.getFaqsByCategory(category));
    }

    /**
     * Get all categories.
     * GET /api/faq/categories
     */
    @GetMapping("/categories")
    public ResponseEntity<List<String>> getCategories() {
        return ResponseEntity.ok(faqService.getAllCategories());
    }

    /**
     * Add a new FAQ (admin).
     * POST /api/faq
     */
    @PostMapping
    public ResponseEntity<Faq> addFaq(@RequestBody Faq faq) {
        Faq saved = faqService.addFaq(faq);
        return ResponseEntity.ok(saved);
    }

    /**
     * Update a FAQ (admin).
     * PUT /api/faq/{id}
     */
    @PutMapping("/{id}")
    public ResponseEntity<Faq> updateFaq(@PathVariable Long id, @RequestBody Faq faq) {
        try {
            Faq updated = faqService.updateFaq(id, faq);
            return ResponseEntity.ok(updated);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * Delete a FAQ (admin).
     * DELETE /api/faq/{id}
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, String>> deleteFaq(@PathVariable Long id) {
        faqService.deleteFaq(id);
        return ResponseEntity.ok(Map.of("message", "FAQ deleted successfully"));
    }

    /**
     * Retrain bot — regenerate all keywords.
     * POST /api/faq/retrain
     */
    @PostMapping("/retrain")
    public ResponseEntity<Map<String, String>> retrainBot() {
        faqService.retrainAll();
        return ResponseEntity.ok(Map.of("message", "Bot retrained successfully! All keywords updated."));
    }

    /**
     * Search FAQs.
     * GET /api/faq/search?q=java
     */
    @GetMapping("/search")
    public ResponseEntity<List<Faq>> searchFaqs(@RequestParam("q") String query) {
        return ResponseEntity.ok(faqService.searchFaqs(query));
    }
}
