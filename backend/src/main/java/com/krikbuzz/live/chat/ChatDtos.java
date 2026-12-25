package com.krikbuzz.live.chat;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.time.Instant;

public final class ChatDtos {

    private ChatDtos() {}

    public record SendMessageRequest(
            @NotBlank(message = "Message cannot be empty.")
            @Size(max = 500, message = "Message cannot exceed 500 characters.")
            String content
    ) {}

    public record ChatMessageDto(
            Long id,
            String matchId,
            Long userId,
            String username,
            String displayName,
            String userRole,
            String content,
            Instant createdAt
    ) {
        public static ChatMessageDto from(ChatMessage m) {
            return new ChatMessageDto(
                    m.getId(),
                    m.getMatchId(),
                    m.getUserId(),
                    m.getUsername(),
                    m.getDisplayName(),
                    m.getUserRole(),
                    m.getContent(),
                    m.getCreatedAt()
            );
        }
    }
}
