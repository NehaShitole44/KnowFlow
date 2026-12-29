
package com.knowflow.knowflow.repository;

import com.knowflow.knowflow.entity.ChatHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

public interface ChatHistoryRepository extends JpaRepository<ChatHistory, Long> {

    // Get only the logged-in user's chats
    List<ChatHistory> findAllByUser_IdOrderByCreatedAtDesc(Long userId);

    // Delete only the logged-in user's chats
    @Modifying
    @Transactional
    @Query("DELETE FROM ChatHistory c WHERE c.user.id = :userId")
    void deleteAllChatsByUserId(@Param("userId") Long userId);
}
