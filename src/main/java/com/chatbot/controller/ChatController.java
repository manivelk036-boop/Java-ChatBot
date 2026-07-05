package com.chatbot.controller;

import com.chatbot.entity.ChatHistory;
import com.chatbot.service.ChatHistoryService;
import com.chatbot.service.ChatService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * ChatController handles chat messaging endpoints.
 */
@RestController
@RequestMapping("/api/chat")
@CrossOrigin(origins = "*")
public class ChatController {

    @Autowired
    private ChatService chatService;

    @Autowired
    private ChatHistoryService chatHistoryService;

    /**
     * Send a message and get a bot response.
     * POST /api/chat
     * Body: { "username": "Guest", "message": "What is Java?" }
     */
    @PostMapping
    public ResponseEntity<Map<String, Object>> sendMessage(@RequestBody Map<String, String> request) {
        String username = request.getOrDefault("username", "Guest");
        String message = request.get("message");

        if (message == null || message.isBlank()) {
            return ResponseEntity.badRequest().body(Map.of("error", "Message cannot be empty"));
        }

        Map<String, Object> response = chatService.processMessage(username, message);
        return ResponseEntity.ok(response);
    }

    /**
     * Get auto-suggest questions.
     * GET /api/chat/suggest?q=java
     */
    @GetMapping("/suggest")
    public ResponseEntity<List<String>> suggestQuestions(@RequestParam("q") String query) {
        List<String> suggestions = chatService.suggestQuestions(query);
        return ResponseEntity.ok(suggestions);
    }

    /**
     * Get chat history for a user.
     * GET /api/chat/history?username=Guest
     */
    @GetMapping("/history")
    public ResponseEntity<List<ChatHistory>> getHistory(
            @RequestParam(value = "username", defaultValue = "Guest") String username) {
        List<ChatHistory> history = chatHistoryService.getHistoryByUsername(username);
        return ResponseEntity.ok(history);
    }

    /**
     * Search chat history.
     * GET /api/chat/history/search?username=Guest&keyword=java
     */
    @GetMapping("/history/search")
    public ResponseEntity<List<ChatHistory>> searchHistory(
            @RequestParam(value = "username", defaultValue = "Guest") String username,
            @RequestParam("keyword") String keyword) {
        List<ChatHistory> results = chatHistoryService.searchHistory(username, keyword);
        return ResponseEntity.ok(results);
    }
}
