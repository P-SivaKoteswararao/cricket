package com.krikbuzz.live.prediction;

public enum PredictionBucket {
    ZERO_TO_FIVE("0-5 runs", 0, 5, 0),
    SIX_TO_TEN("6-10 runs", 6, 10, 1),
    ELEVEN_PLUS("11+ runs", 11, Integer.MAX_VALUE, 2);

    private final String label;
    private final int minRuns;
    private final int maxRuns;
    private final int orderIndex;

    PredictionBucket(String label, int minRuns, int maxRuns, int orderIndex) {
        this.label = label;
        this.minRuns = minRuns;
        this.maxRuns = maxRuns;
        this.orderIndex = orderIndex;
    }

    public String getLabel() { return label; }
    public int getMinRuns() { return minRuns; }
    public int getMaxRuns() { return maxRuns; }
    public int getOrderIndex() { return orderIndex; }

    public static PredictionBucket fromRuns(int runs) {
        if (runs <= 5) return ZERO_TO_FIVE;
        if (runs <= 10) return SIX_TO_TEN;
        return ELEVEN_PLUS;
    }

    public int calculatePoints(PredictionBucket actual) {
        int diff = Math.abs(this.orderIndex - actual.orderIndex);
        if (diff == 0) return 10;
        if (diff == 1) return 3;
        return 0;
    }
}
