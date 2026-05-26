package com.rvrjc.chatbot.controller;

import com.rvrjc.chatbot.dto.ChatRequest;
import com.rvrjc.chatbot.dto.ChatResponse;
import com.rvrjc.chatbot.dto.HistoryResponse;
import com.rvrjc.chatbot.service.ChatService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@Slf4j
@RestController
@RequestMapping("/api/chat")
public class ChatController {

    @Autowired
    private ChatService chatService;

    /** Send a message; sessionId is auto-generated if absent. */
    @PostMapping
    public ResponseEntity<ChatResponse> chat(@RequestBody ChatRequest request) {
        String sessionId = (request.getSessionId() == null || request.getSessionId().isBlank())
                ? UUID.randomUUID().toString()
                : request.getSessionId();

        if (request.getMessage() == null || request.getMessage().isBlank()) {
            return ResponseEntity.badRequest()
                    .body(new ChatResponse(sessionId, "Please enter a message.", "error"));
        }

        log.info("Chat [session={}] : {}", sessionId, request.getMessage());
        String reply = chatService.processMessage(sessionId, request.getMessage());
        return ResponseEntity.ok(new ChatResponse(sessionId, reply, "assistant"));
    }

    /** Retrieve full conversation history for a session. */
    @GetMapping("/history/{sessionId}")
    public ResponseEntity<List<HistoryResponse>> history(@PathVariable String sessionId) {
        return ResponseEntity.ok(chatService.getHistory(sessionId));
    }

    /** Generate a fresh session ID. */
    @GetMapping("/session/new")
    public ResponseEntity<Map<String, String>> newSession() {
        return ResponseEntity.ok(Map.of("sessionId", UUID.randomUUID().toString()));
    }

    /** Clear all messages for a session. */
    @DeleteMapping("/session/{sessionId}")
    public ResponseEntity<Map<String, String>> clearSession(@PathVariable String sessionId) {
        chatService.clearSession(sessionId);
        return ResponseEntity.ok(Map.of("message", "Session cleared"));
    }

    /** Health / ready probe. */
    @GetMapping("/health")
    public ResponseEntity<Map<String, String>> health() {
        return ResponseEntity.ok(Map.of("status", "ok", "service", "RVRJC AI Chatbot"));
    }
}
