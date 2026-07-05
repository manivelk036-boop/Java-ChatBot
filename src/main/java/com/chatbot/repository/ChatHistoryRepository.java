package com.chatbot.repository;

import com.chatbot.entity.ChatHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface ChatHistoryRepository extends JpaRepository<ChatHistory, Long> {

    List<ChatHistory> findByUsernameOrderByCreatedAtDesc(String username);

    List<ChatHistory> findAllByOrderByCreatedAtDesc();

    @Query("SELECT ch FROM ChatHistory ch WHERE ch.username = :username AND " +
           "(LOWER(ch.message) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(ch.response) LIKE LOWER(CONCAT('%', :keyword, '%'))) " +
           "ORDER BY ch.createdAt DESC")
    List<ChatHistory> searchHistory(@Param("username") String username, @Param("keyword") String keyword);

    @Query("SELECT COUNT(ch) FROM ChatHistory ch")
    long countTotalChats();

    @Query("SELECT COUNT(DISTINCT ch.username) FROM ChatHistory ch")
    long countDistinctUsers();
}
