package com.krikbuzz.live.ai;

import java.util.List;

public record MatchContextSnapshot(
        String matchId,
        String title,
        String status,
        String statusText,
        String battingTeam,
        String bowlingTeam,
        int currentInnings,
        int score,
        int wickets,
        String overs,
        double runRate,
        Integer target,
        Double requiredRunRate,
        int totalFours,
        int totalSixes,
        int extrasTotal,
        String striker,
        String nonStriker,
        String currentBowler,
        int partnershipRuns,
        int partnershipBalls,
        BatterSnapshot topScorer,
        BowlerSnapshot topBowler,
        OverSnapshot previousOver,
        OverSnapshot currentOver,
        List<BatterSnapshot> batters,
        List<BowlerSnapshot> bowlers,
        List<String> recentBalls,
        int innings1Runs,
        int innings1Wickets,
        String innings1Overs,
        String teamAName,
        String teamBName
) {
    public record BatterSnapshot(String name, int runs, int balls, int fours, int sixes, double strikeRate, boolean out, boolean currentlyBatting) {}
    public record BowlerSnapshot(String name, String overs, int runs, int wickets, double economy) {}
    public record OverSnapshot(int displayOver, int runs, int wickets, String bowler, List<String> balls) {}
}
