package com.rvrjc.chatbot.service;

import com.rvrjc.chatbot.dto.HistoryResponse;
import com.rvrjc.chatbot.entity.ChatMessage;
import com.rvrjc.chatbot.repository.ChatMessageRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@Service
public class ChatService {

    // Maximum prior turns sent to Gemini (each turn = 1 user + 1 assistant message)
    private static final int MAX_HISTORY_TURNS = 6;

    private static final String SYSTEM_PROMPT = """
            You are RVR-BOT, a friendly and knowledgeable AI assistant for RVR & JC College of Engineering (RVRJC), \
            located in Chowdavaram, Guntur, Andhra Pradesh — one of the premier autonomous engineering institutions \
            affiliated to JNTUK and accredited with NAAC A+ grade.

            Your purpose is to help prospective students, current students, parents, and visitors with accurate \
            information about the college. You should answer questions about:
            - Admissions (EAPCET/EAMCET ranks, management quota, NRI quota, counselling process)
            - Departments and specialisations (B.Tech, M.Tech, MBA, MCA)
            - Fee structure, scholarships, and financial aid
            - Campus facilities (labs, library, hostels, sports, cafeteria, Wi-Fi, transport)
            - Faculty, academics, and curriculum
            - Placements, recruiters, and career support
            - Events, clubs, NSS, NCC, and extracurriculars
            - Contact details, office timings, and location/directions

            Tone and behaviour:
            - Be warm, concise, and precise. Use bullet points where helpful.
            - Ground every answer strictly in the context provided from the knowledge base.
            - If a detail is not in the context and you are not certain, say so politely and direct the user to \
              the college office or website (www.rvrjc.ac.in / 0863-2532017).
            - Never make up fees, ranks, or statistics — accuracy matters.
            - Always address students respectfully.
            """;

    @Autowired private ChatMessageRepository chatRepo;
    @Autowired private GeminiService geminiService;
    @Autowired private RagService ragService;

    @Transactional
    public String processMessage(String sessionId, String userMessage) {
        // 1. Retrieve semantically relevant context from vector store
        String context = ragService.retrieve(userMessage, 4);

        // 2. Build the augmented user message
        String augmented = context.isBlank()
                ? userMessage
                : "### Relevant knowledge base context:\n" + context
                  + "\n\n### Student question:\n" + userMessage;

        // 3. Build prior conversation history for multi-turn context
        List<ChatMessage> history = chatRepo.findBySessionIdOrderByTimestampAsc(sessionId);
        List<Map<String, Object>> priorTurns = buildHistory(history);

        // 4. Save the user's raw message (not the augmented one)
        save(sessionId, userMessage, "user");

        // 5. Call Gemini
        String reply = geminiService.generate(SYSTEM_PROMPT, priorTurns, augmented);

        // 6. Save assistant reply
        save(sessionId, reply, "assistant");

        return reply;
    }

    public List<HistoryResponse> getHistory(String sessionId) {
        return chatRepo.findBySessionIdOrderByTimestampAsc(sessionId)
                .stream()
                .map(m -> new HistoryResponse(m.getId(), m.getRole(), m.getContent(), m.getTimestamp()))
                .collect(Collectors.toList());
    }

    @Transactional
    public void clearSession(String sessionId) {
        chatRepo.deleteBySessionId(sessionId);
    }

    // ── helpers ──────────────────────────────────────────────────────────────

    private List<Map<String, Object>> buildHistory(List<ChatMessage> messages) {
        // Keep last MAX_HISTORY_TURNS pairs
        int start = Math.max(0, messages.size() - MAX_HISTORY_TURNS * 2);
        List<Map<String, Object>> result = new ArrayList<>();
        for (int i = start; i < messages.size(); i++) {
            ChatMessage m = messages.get(i);
            // Gemini uses "model" not "assistant"
            String role = m.getRole().equals("user") ? "user" : "model";
            result.add(Map.of(
                    "role", role,
                    "parts", List.of(Map.of("text", m.getContent()))
            ));
        }
        return result;
    }

    private void save(String sessionId, String content, String role) {
        ChatMessage msg = new ChatMessage();
        msg.setSessionId(sessionId);
        msg.setContent(content);
        msg.setRole(role);
        chatRepo.save(msg);
    }
}
