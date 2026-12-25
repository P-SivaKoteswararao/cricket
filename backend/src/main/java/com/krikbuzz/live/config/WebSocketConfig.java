package com.krikbuzz.live.config;

import com.krikbuzz.live.websocket.MatchWebSocketHandler;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.socket.config.annotation.EnableWebSocket;
import org.springframework.web.socket.config.annotation.WebSocketConfigurer;
import org.springframework.web.socket.config.annotation.WebSocketHandlerRegistry;

@Configuration
@EnableWebSocket
public class WebSocketConfig implements WebSocketConfigurer {

    private final MatchWebSocketHandler matchWebSocketHandler;
    private final AppProperties appProperties;

    public WebSocketConfig(MatchWebSocketHandler matchWebSocketHandler, AppProperties appProperties) {
        this.matchWebSocketHandler = matchWebSocketHandler;
        this.appProperties = appProperties;
    }

    @Override
    public void registerWebSocketHandlers(WebSocketHandlerRegistry registry) {
        String[] origins = appProperties.getCors().getAllowedOrigins().toArray(new String[0]);
        registry.addHandler(matchWebSocketHandler, "/ws")
                .setAllowedOrigins(origins);
    }
}
