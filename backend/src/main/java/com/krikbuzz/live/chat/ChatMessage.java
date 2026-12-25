package com.krikbuzz.live.chat;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "chat_messages", indexes = {
        @Index(name = "idx_chat_match_time", columnList = "match_id, created_at DESC")
})
public class ChatMessage {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "match_id", nullable = false, length = 64)
    private String matchId;

    @Column(nullable = false)
    private Long userId;

    @Column(nullable = false, length = 40)
    private String username;

    @Column(nullable = false, length = 80)
    private String displayName;

    @Column(nullable = false, length = 16)
    private String userRole;

    @Column(nullable = false, length = 500)
    private String content;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt = Instant.now();

    public ChatMessage() {}

    public ChatMessage(String matchId, Long userId, String username, String displayName, String userRole, String content) {
        this.matchId = matchId;
        this.userId = userId;
        this.username = username;
        this.displayName = displayName;
        this.userRole = userRole;
        this.content = content;
        this.createdAt = Instant.now();
    }

    public Long getId() { return id; }
    public String getMatchId() { return matchId; }
    public Long getUserId() { return userId; }
    public String getUsername() { return username; }
    public String getDisplayName() { return displayName; }
    public String getUserRole() { return userRole; }
    public String getContent() { return content; }
    public Instant getCreatedAt() { return createdAt; }
}
