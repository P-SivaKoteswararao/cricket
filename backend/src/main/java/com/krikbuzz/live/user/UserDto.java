package com.krikbuzz.live.user;

import java.time.Instant;

public record UserDto(
        Long id,
        String username,
        String email,
        String displayName,
        Role role,
        int totalPoints,
        int correctPredictions,
        int totalPredictions,
        Instant createdAt
) {
    public static UserDto from(User user) {
        return new UserDto(
                user.getId(),
                user.getUsername(),
                user.getEmail(),
                user.getDisplayName(),
                user.getRole(),
                user.getTotalPoints(),
                user.getCorrectPredictions(),
                user.getTotalPredictions(),
                user.getCreatedAt()
        );
    }
}
