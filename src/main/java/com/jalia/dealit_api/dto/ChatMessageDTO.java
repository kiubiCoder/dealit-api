package com.jalia.dealit_api.dto;

import lombok.Data;

@Data
public class ChatMessageDTO {
    private String senderId;
    private String text;
    private String timestamp;
}