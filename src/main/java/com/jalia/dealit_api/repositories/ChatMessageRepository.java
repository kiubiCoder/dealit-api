package com.jalia.dealit_api.repositories;

import com.jalia.dealit_api.entities.ChatMessage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Repository
public interface ChatMessageRepository extends JpaRepository<ChatMessage, UUID> {
    // Récupère l'historique pour un chat donné
    List<ChatMessage> findByChatIdOrderByTimestampAsc(String chatId);

    // Pour la liste des conversations : trouve les IDs de chat uniques où l'utilisateur a participé
    @Query("SELECT DISTINCT m FROM ChatMessage m WHERE m.chatId LIKE %:userId%")
    List<ChatMessage> findChatIdsByUserId(@Param("userId") String userId);

    long countByChatIdAndSenderIdNotAndIsReadFalse(String chatId, String userId);

    // Marquer tout comme lu pour un chat précis
    @Modifying
    @Transactional
    @Query("UPDATE ChatMessage m SET m.isRead = true WHERE m.chatId = :chatId AND m.senderId <> :userId")
    void markAllAsReadInChat(@Param("chatId") String chatId, @Param("userId") String userId);

    // Global : Marquer tout comme lu pour TOUTES les conversations d'un utilisateur
    @Modifying
    @Transactional
    @Query("UPDATE ChatMessage m SET m.isRead = true WHERE m.chatId LIKE %:userId% AND m.senderId <> :userId")
    void markAllAsReadForUser(@Param("userId") String userId);

    Long countBySenderIdNotAndIsReadFalseAndChatIdLike(String userId, String s);
}