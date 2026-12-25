package com.krikbuzz.live.websocket;

import java.time.Instant;

public record WsMessageDto(
        String type,
        String matchId,
        Long seq,
        boolean replayed,
        Object payload,
        Instant timestamp
) {
    public static WsMessageDto live(String type, String matchId, Long seq, Object payload) {
        return new WsMessageDto(type, matchId, seq, false, payload, Instant.now());
    }

    public static WsMessageDto replay(String type, String matchId, Long seq, Object payload) {
        return new WsMessageDto(type, matchId, seq, true, payload, Instant.now());
    }
}
