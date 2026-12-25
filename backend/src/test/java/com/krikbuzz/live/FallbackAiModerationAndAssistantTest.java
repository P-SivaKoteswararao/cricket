package com.krikbuzz.live;

import com.krikbuzz.live.ai.FallbackGroundedAiProvider;
import com.krikbuzz.live.ai.MatchContextSnapshot;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class FallbackAiModerationAndAssistantTest {

    private final FallbackGroundedAiProvider provider = new FallbackGroundedAiProvider();

    @Test
    void moderationBlocksAbusiveAndAllowsCleanMessages() {
        assertTrue(provider.moderateMessage("What a brilliant cover drive!").allowed());
        assertFalse(provider.moderateMessage("You are a complete asshole").allowed());
        assertFalse(provider.moderateMessage("I will kill you loser").allowed());
        assertEquals("ABUSIVE_LANGUAGE", provider.moderateMessage("stop playing shit cricket").category());
    }

    @Test
    void assistantAnswersStrictlyFromSnapshot() {
        MatchContextSnapshot snapshot = new MatchContextSnapshot(
                "demo", "India XI vs Australia XI", "LIVE", "IND batting",
                "India XI", "Australia XI", 1, 78, 2, "8.3", 9.18,
                null, null, 7, 3, 4, "V. Kohli", "S. Yadav", "P. Cummins",
                36, 22,
                new MatchContextSnapshot.BatterSnapshot("V. Kohli", 42, 24, 5, 2, 175.0, false, true),
                new MatchContextSnapshot.BowlerSnapshot("M. Starc", "3.0", 24, 2, 8.0),
                new MatchContextSnapshot.OverSnapshot(8, 12, 0, "A. Zampa", List.of("1", "4", "0", "6", "1", "0")),
                new MatchContextSnapshot.OverSnapshot(9, 5, 0, "P. Cummins", List.of("1", "4", "0")),
                List.of(), List.of(), List.of("1", "4", "0"),
                78, 2, "8.3", "India XI", "Australia XI"
        );

        String topScorer = provider.answerMatchQuestion("", "Who is the top scorer?", snapshot);
        assertTrue(topScorer.contains("V. Kohli"));
        assertTrue(topScorer.contains("42"));

        String runRate = provider.answerMatchQuestion("", "What is the current run rate?", snapshot);
        assertTrue(runRate.contains("9.18"));

        String wickets = provider.answerMatchQuestion("", "How many wickets have fallen?", snapshot);
        assertTrue(wickets.contains("2"));

        String prevOver = provider.answerMatchQuestion("", "What happened in the previous over?", snapshot);
        assertTrue(prevOver.contains("12"));
        assertTrue(prevOver.contains("Over 8"));

        String boundaries = provider.answerMatchQuestion("", "How many boundaries have been scored?", snapshot);
        assertTrue(boundaries.contains("10"));
        assertTrue(boundaries.contains("7 fours"));
        assertTrue(boundaries.contains("3 sixes"));
    }
}
