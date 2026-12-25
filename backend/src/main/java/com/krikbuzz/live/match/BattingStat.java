package com.krikbuzz.live.match;

import jakarta.persistence.*;

@Entity
@Table(name = "batting_stats", indexes = {
        @Index(name = "idx_batting_match_cycle_inn", columnList = "match_id, cycle_number, innings_number")
})
public class BattingStat {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "match_id", nullable = false, length = 64)
    private String matchId;

    @Column(name = "cycle_number", nullable = false)
    private int cycleNumber = 1;

    @Column(name = "innings_number", nullable = false)
    private int inningsNumber;

    @Column(nullable = false, length = 80)
    private String playerName;

    @Column(nullable = false)
    private int battingOrder;

    @Column(nullable = false)
    private int runs = 0;

    @Column(nullable = false)
    private int balls = 0;

    @Column(nullable = false)
    private int fours = 0;

    @Column(nullable = false)
    private int sixes = 0;

    @Column(nullable = false)
    private boolean out = false;

    @Column(nullable = false)
    private boolean currentlyBatting = false;

    @Column(length = 120)
    private String dismissalText = "not out";

    public BattingStat() {}

    public BattingStat(String matchId, int cycleNumber, int inningsNumber, String playerName, int battingOrder) {
        this.matchId = matchId;
        this.cycleNumber = cycleNumber;
        this.inningsNumber = inningsNumber;
        this.playerName = playerName;
        this.battingOrder = battingOrder;
    }

    public Long getId() { return id; }
    public String getMatchId() { return matchId; }
    public int getCycleNumber() { return cycleNumber; }
    public int getInningsNumber() { return inningsNumber; }
    public String getPlayerName() { return playerName; }
    public int getBattingOrder() { return battingOrder; }
    public int getRuns() { return runs; }
    public void setRuns(int runs) { this.runs = runs; }
    public int getBalls() { return balls; }
    public void setBalls(int balls) { this.balls = balls; }
    public int getFours() { return fours; }
    public void setFours(int fours) { this.fours = fours; }
    public int getSixes() { return sixes; }
    public void setSixes(int sixes) { this.sixes = sixes; }
    public boolean isOut() { return out; }
    public void setOut(boolean out) { this.out = out; }
    public boolean isCurrentlyBatting() { return currentlyBatting; }
    public void setCurrentlyBatting(boolean currentlyBatting) { this.currentlyBatting = currentlyBatting; }
    public String getDismissalText() { return dismissalText; }
    public void setDismissalText(String dismissalText) { this.dismissalText = dismissalText; }

    public double getStrikeRate() {
        if (balls <= 0) return 0.0;
        return Math.round(((runs * 100.0) / balls) * 100.0) / 100.0;
    }
}
