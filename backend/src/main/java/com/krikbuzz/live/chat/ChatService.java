package com.krikbuzz.live.chat;

import com.krikbuzz.live.ai.AiModerationService;
import com.krikbuzz.live.auth.AuthService;
import com.krikbuzz.live.chat.ChatDtos.ChatMessageDto;
import com.krikbuzz.live.chat.ChatDtos.SendMessageRequest;
import com.krikbuzz.live.exception.ResourceNotFoundException;
import com.krikbuzz.live.match.MatchRepository;
import com.krikbuzz.live.user.User;
import com.krikbuzz.live.websocket.WebSocketSessionRegistry;
import com.krikbuzz.live.websocket.WsMessageDto;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Service
public class ChatService {

    private final ChatMessageRepository chatMessageRepository;
    private final MatchRepository matchRepository;
    private final AuthService authService;
    private final ChatRateLimiter rateLimiter;
    private final AiModerationService moderationService;
    private final WebSocketSessionRegistry wsRegistry;

    public ChatService(
            ChatMessageRepository chatMessageRepository,
            MatchRepository matchRepository,
            AuthService authService,
            ChatRateLimiter rateLimiter,
            AiModerationService moderationService,
            WebSocketSessionRegistry wsRegistry
    ) {
        this.chatMessageRepository = chatMessageRepository;
        this.matchRepository = matchRepository;
        this.authService = authService;
        this.rateLimiter = rateLimiter;
        this.moderationService = moderationService;
        this.wsRegistry = wsRegistry;
    }

    @Transactional(readOnly = true)
    public List<ChatMessageDto> getHistory(String matchId, int limit) {
        if (!matchRepository.existsById(matchId)) {
            throw new ResourceNotFoundException("Match not found: " + matchId);
        }
        int safeLimit = Math.max(1, Math.min(limit, 150));
        List<ChatMessage> latest = new ArrayList<>(
                chatMessageRepository.findByMatchIdOrderByCreatedAtDesc(matchId, PageRequest.of(0, safeLimit))
        );
        Collections.reverse(latest);
        return latest.stream().map(ChatMessageDto::from).toList();
    }

    @Transactional
    public ChatMessageDto postMessage(String matchId, String userEmail, SendMessageRequest request) {
        if (!matchRepository.existsById(matchId)) {
            throw new ResourceNotFoundException("Match not found: " + matchId);
        }
        User user = authService.getUserEntity(userEmail);
        String trimmed = request.content().trim();

        // 1. Server-side rate limiting (5 messages per 10 seconds)
        rateLimiter.checkAndRecord(user.getId());

        // 2. AI moderation check (throws ModerationRejectedException -> HTTP 422)
        moderationService.validateOrThrow(trimmed);

        // 3. Persist message
        ChatMessage saved = chatMessageRepository.save(new ChatMessage(
                matchId,
                user.getId(),
                user.getUsername(),
                user.getDisplayName(),
                user.getRole().name(),
                trimmed
        ));
        ChatMessageDto dto = ChatMessageDto.from(saved);

        // 4. Broadcast live to match chat room
        wsRegistry.broadcast(matchId, WsMessageDto.live("CHAT_MESSAGE", matchId, null, dto));
        return dto;
    }
}
