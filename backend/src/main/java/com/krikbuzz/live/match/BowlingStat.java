package com.krikbuzz.live.match;

import jakarta.persistence.*;

@Entity
@Table(name = "bowling_stats", indexes = {
        @Index(name = "idx_bowling_match_cycle_inn", columnList = "match_id, cycle_number, innings_number")
})
public class BowlingStat {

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
    private String bowlerName;

    @Column(nullable = false)
    private int bowlingOrder;

    @Column(nullable = false)
    private int legalBalls = 0;

    @Column(nullable = false)
    private int runsConceded = 0;

    @Column(nullable = false)
    private int wickets = 0;

    @Column(nullable = false)
    private int maidens = 0;

    @Column(nullable = false)
    private int wides = 0;

    @Column(nullable = false)
    private int noBalls = 0;

    @Column(nullable = false)
    private int currentOverRuns = 0;

    public BowlingStat() {}

    public BowlingStat(String matchId, int cycleNumber, int inningsNumber, String bowlerName, int bowlingOrder) {
        this.matchId = matchId;
        this.cycleNumber = cycleNumber;
        this.inningsNumber = inningsNumber;
        this.bowlerName = bowlerName;
        this.bowlingOrder = bowlingOrder;
    }

    public Long getId() { return id; }
    public String getMatchId() { return matchId; }
    public int getCycleNumber() { return cycleNumber; }
    public int getInningsNumber() { return inningsNumber; }
    public String getBowlerName() { return bowlerName; }
    public int getBowlingOrder() { return bowlingOrder; }
    public int getLegalBalls() { return legalBalls; }
    public void setLegalBalls(int legalBalls) { this.legalBalls = legalBalls; }
    public int getRunsConceded() { return runsConceded; }
    public void setRunsConceded(int runsConceded) { this.runsConceded = runsConceded; }
    public int getWickets() { return wickets; }
    public void setWickets(int wickets) { this.wickets = wickets; }
    public int getMaidens() { return maidens; }
    public void setMaidens(int maidens) { this.maidens = maidens; }
    public int getWides() { return wides; }
    public void setWides(int wides) { this.wides = wides; }
    public int getNoBalls() { return noBalls; }
    public void setNoBalls(int noBalls) { this.noBalls = noBalls; }
    public int getCurrentOverRuns() { return currentOverRuns; }
    public void setCurrentOverRuns(int currentOverRuns) { this.currentOverRuns = currentOverRuns; }

    public String getOversDisplay() {
        return Match.formatOvers(legalBalls);
    }

    public double getEconomy() {
        if (legalBalls <= 0) return 0.0;
        return Math.round((runsConceded / (legalBalls / 6.0)) * 100.0) / 100.0;
    }
}
