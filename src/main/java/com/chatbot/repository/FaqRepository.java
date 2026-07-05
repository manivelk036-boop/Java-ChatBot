package com.chatbot.repository;

import com.chatbot.entity.Faq;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface FaqRepository extends JpaRepository<Faq, Long> {

    List<Faq> findByCategory(String category);

    @Query("SELECT DISTINCT f.category FROM Faq f")
    List<String> findAllCategories();

    @Query("SELECT f FROM Faq f WHERE LOWER(f.question) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    List<Faq> searchByQuestion(@Param("keyword") String keyword);

    @Query("SELECT f FROM Faq f WHERE LOWER(f.keywords) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    List<Faq> searchByKeywords(@Param("keyword") String keyword);
}
