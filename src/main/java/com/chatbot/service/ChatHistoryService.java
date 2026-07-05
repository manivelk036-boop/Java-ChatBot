package com.chatbot.service;

import com.chatbot.entity.ChatHistory;
import com.chatbot.repository.ChatHistoryRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * ChatHistoryService handles chat history retrieval and search.
 */
@Service
public class ChatHistoryService {

    @Autowired
    private ChatHistoryRepository chatHistoryRepository;

    /**
     * Get chat history for a specific user.
     */
    public List<ChatHistory> getHistoryByUsername(String username) {
        return chatHistoryRepository.findByUsernameOrderByCreatedAtDesc(username);
    }

    /**
     * Get all chat history (admin).
     */
    public List<ChatHistory> getAllHistory() {
        return chatHistoryRepository.findAllByOrderByCreatedAtDesc();
    }

    /**
     * Search chat history for a user.
     */
    public List<ChatHistory> searchHistory(String username, String keyword) {
        return chatHistoryRepository.searchHistory(username, keyword);
    }

    /**
     * Get total chat count.
     */
    public long getTotalChats() {
        return chatHistoryRepository.countTotalChats();
    }

    /**
     * Get distinct user count.
     */
    public long getDistinctUsers() {
        return chatHistoryRepository.countDistinctUsers();
    }

    /**
     * Clear all chat history (admin).
     */
    public void clearAllHistory() {
        chatHistoryRepository.deleteAll();
    }
}
