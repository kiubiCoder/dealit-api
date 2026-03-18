package com.jalia.dealit_api.controllers;

import com.jalia.dealit_api.entities.ChatMessage;
import com.jalia.dealit_api.repositories.ChatMessageRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("ideal/api/v1/chat")
@RequiredArgsConstructor
public class ChatRestController {

    private final ChatMessageRepository messageRepository;

    // Utilisé par ChatService._loadHistory() en Flutter
    @GetMapping("/history/{chatId}")
    public ResponseEntity<List<ChatMessage>> getChatHistory(@PathVariable String chatId) {
        return ResponseEntity.ok(messageRepository.findByChatIdOrderByTimestampAsc(chatId));
    }

    // Utilisé par ChatListScreen pour voir ses discussions
    @GetMapping("/user/{userId}/conversations")
    public ResponseEntity<List<ChatMessage>> getUserConversations(@PathVariable String userId) {
        return ResponseEntity.ok(messageRepository.findChatIdsByUserId(userId));
    }

    @PutMapping("/read-all/{userId}")
    public ResponseEntity<Void> markAllRead(@PathVariable String userId) {
        messageRepository.markAllAsReadForUser(userId);
        return ResponseEntity.ok().build();
    }

    @PutMapping("/read-chat/{chatId}/{userId}")
    public ResponseEntity<Void> markChatRead(@PathVariable String chatId, @PathVariable String userId) {
        messageRepository.markAllAsReadInChat(chatId, userId);
        return ResponseEntity.ok().build();
    }

    // Pour le badge dynamique : récupère le total des non lus
    @GetMapping("/unread-count/{userId}")
    public ResponseEntity<Long> getUnreadCount(@PathVariable String userId) {

        String pattern = "%" + userId + "%";
        long count = messageRepository.countBySenderIdNotAndIsReadFalseAndChatIdLike(userId, pattern);
        return ResponseEntity.ok(count);
    }


}
