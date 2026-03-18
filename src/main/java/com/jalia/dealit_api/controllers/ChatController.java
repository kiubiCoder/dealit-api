package com.jalia.dealit_api.controllers;

import com.jalia.dealit_api.dto.ChatMessageDTO;
import com.jalia.dealit_api.entities.ChatMessage;
import com.jalia.dealit_api.repositories.ChatMessageRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.messaging.handler.annotation.DestinationVariable;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.time.LocalDateTime;
import java.util.List;

@Controller
@RequiredArgsConstructor
public class ChatController {

    private final SimpMessagingTemplate messagingTemplate;
    private final ChatMessageRepository messageRepository;

    @MessageMapping("/chat/{chatId}")
    public void processMessage(@DestinationVariable String chatId, ChatMessageDTO messageDTO) {
        // Sauvegarde
        ChatMessage message = new ChatMessage();
        message.setChatId(chatId);
        message.setSenderId(messageDTO.getSenderId());
        message.setText(messageDTO.getText());
        message.setTimestamp(LocalDateTime.now());
        messageRepository.save(message);

        // Diffusion (On renvoie l'objet reçu pour mettre à jour l'UI instantanément)
        messagingTemplate.convertAndSend("/topic/chat/" + chatId, messageDTO);
    }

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
}
