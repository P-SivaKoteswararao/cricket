package com.krikbuzz.live.leaderboard;

import java.util.List;

public final class LeaderboardDtos {

    private LeaderboardDtos() {}

    public record LeaderboardEntryDto(
            int rank,
            Long userId,
            String username,
            String displayName,
            int totalPoints,
            int correctPredictions,
            int totalPredictions,
            double accuracyPercent,
            boolean isCurrentUser
    ) {}

    public record LeaderboardResponseDto(
            List<LeaderboardEntryDto> podium,
            List<LeaderboardEntryDto> entries,
            LeaderboardEntryDto currentUserRank,
            int totalFans
    ) {}
}
