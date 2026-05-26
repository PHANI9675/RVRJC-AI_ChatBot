package com.rvrjc.chatbot.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
public class HistoryResponse {
    private Long id;
    private String role;
    private String content;
    private LocalDateTime timestamp;
}
