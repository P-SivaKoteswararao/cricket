package com.krikbuzz.live.chat;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ChatMessageRepository extends JpaRepository<ChatMessage, Long> {
    List<ChatMessage> findByMatchIdOrderByCreatedAtDesc(String matchId, Pageable pageable);
    long countByMatchId(String matchId);
}
