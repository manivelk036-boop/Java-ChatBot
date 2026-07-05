package com.chatbot.controller;

import com.chatbot.entity.ChatHistory;
import com.chatbot.service.ChatHistoryService;
import com.chatbot.service.FaqService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * AdminController handles admin-specific operations.
 */
@RestController
@RequestMapping("/api/admin")
@CrossOrigin(origins = "*")
public class AdminController {

    @Autowired
    private FaqService faqService;

    @Autowired
    private ChatHistoryService chatHistoryService;

    /**
     * Get dashboard statistics.
     * GET /api/admin/stats
     */
    @GetMapping("/stats")
    public ResponseEntity<Map<String, Object>> getStats() {
        Map<String, Object> stats = new LinkedHashMap<>();
        stats.put("totalFaqs", faqService.getAllFaqs().size());
        stats.put("totalCategories", faqService.getAllCategories().size());
        stats.put("totalChats", chatHistoryService.getTotalChats());
        stats.put("totalUsers", chatHistoryService.getDistinctUsers());

        return ResponseEntity.ok(stats);
    }

    /**
     * Get all chat history (admin).
     * GET /api/admin/history
     */
    @GetMapping("/history")
    public ResponseEntity<List<ChatHistory>> getAllHistory() {
        return ResponseEntity.ok(chatHistoryService.getAllHistory());
    }

    /**
     * Clear all chat history (admin).
     * DELETE /api/admin/history
     */
    @DeleteMapping("/history")
    public ResponseEntity<Map<String, String>> clearHistory() {
        chatHistoryService.clearAllHistory();
        return ResponseEntity.ok(Map.of("message", "All chat history cleared"));
    }

    /**
     * Export chat history as JSON.
     * GET /api/admin/export
     */
    @GetMapping("/export")
    public ResponseEntity<List<ChatHistory>> exportHistory() {
        return ResponseEntity.ok(chatHistoryService.getAllHistory());
    }
}
