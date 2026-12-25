package com.krikbuzz.live;

import com.krikbuzz.live.prediction.PredictionBucket;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PredictionBucketTest {

    @Test
    void bucketBoundariesAreAccurate() {
        assertEquals(PredictionBucket.ZERO_TO_FIVE, PredictionBucket.fromRuns(0));
        assertEquals(PredictionBucket.ZERO_TO_FIVE, PredictionBucket.fromRuns(5));
        assertEquals(PredictionBucket.SIX_TO_TEN, PredictionBucket.fromRuns(6));
        assertEquals(PredictionBucket.SIX_TO_TEN, PredictionBucket.fromRuns(10));
        assertEquals(PredictionBucket.ELEVEN_PLUS, PredictionBucket.fromRuns(11));
        assertEquals(PredictionBucket.ELEVEN_PLUS, PredictionBucket.fromRuns(24));
    }

    @Test
    void scoringRulesMatchCompetitionSpec() {
        assertEquals(10, PredictionBucket.ZERO_TO_FIVE.calculatePoints(PredictionBucket.ZERO_TO_FIVE));
        assertEquals(10, PredictionBucket.SIX_TO_TEN.calculatePoints(PredictionBucket.SIX_TO_TEN));
        assertEquals(10, PredictionBucket.ELEVEN_PLUS.calculatePoints(PredictionBucket.ELEVEN_PLUS));

        assertEquals(3, PredictionBucket.ZERO_TO_FIVE.calculatePoints(PredictionBucket.SIX_TO_TEN));
        assertEquals(3, PredictionBucket.SIX_TO_TEN.calculatePoints(PredictionBucket.ZERO_TO_FIVE));
        assertEquals(3, PredictionBucket.SIX_TO_TEN.calculatePoints(PredictionBucket.ELEVEN_PLUS));
        assertEquals(3, PredictionBucket.ELEVEN_PLUS.calculatePoints(PredictionBucket.SIX_TO_TEN));

        assertEquals(0, PredictionBucket.ZERO_TO_FIVE.calculatePoints(PredictionBucket.ELEVEN_PLUS));
        assertEquals(0, PredictionBucket.ELEVEN_PLUS.calculatePoints(PredictionBucket.ZERO_TO_FIVE));
    }
}
