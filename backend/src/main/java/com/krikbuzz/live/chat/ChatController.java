package com.krikbuzz.live.chat;

import com.krikbuzz.live.chat.ChatDtos.ChatMessageDto;
import com.krikbuzz.live.chat.ChatDtos.SendMessageRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/matches/{matchId}/chat")
public class ChatController {

    private final ChatService chatService;

    public ChatController(ChatService chatService) {
        this.chatService = chatService;
    }

    @GetMapping
    public ResponseEntity<List<ChatMessageDto>> getHistory(
            @PathVariable String matchId,
            @RequestParam(defaultValue = "80") int limit
    ) {
        return ResponseEntity.ok(chatService.getHistory(matchId, limit));
    }

    @PostMapping
    public ResponseEntity<ChatMessageDto> sendMessage(
            @PathVariable String matchId,
            @Valid @RequestBody SendMessageRequest request,
            Authentication authentication
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(chatService.postMessage(matchId, authentication.getName(), request));
    }
}
