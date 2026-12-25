package com.krikbuzz.live.ball;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(
        name = "ball_events",
        uniqueConstraints = {
                @UniqueConstraint(name = "uk_ball_match_seq", columnNames = {"match_id", "seq"})
        },
        indexes = {
                @Index(name = "idx_ball_match_seq", columnList = "match_id, seq"),
                @Index(name = "idx_ball_match_cycle_inn_over", columnList = "match_id, cycle_number, innings_number, over_number")
        }
)
public class BallEvent {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "match_id", nullable = false, length = 64)
    private String matchId;

    @Column(nullable = false)
    private long seq;

    @Column(name = "cycle_number", nullable = false)
    private int cycleNumber = 1;

    @Column(name = "innings_number", nullable = false)
    private int inningsNumber;

    @Column(name = "over_number", nullable = false)
    private int overNumber; // 0-indexed over number

    @Column(nullable = false)
    private int ballInOver; // 1..6 for legal delivery, or current ball count for extras

    @Column(nullable = false)
    private boolean legalDelivery = true;

    @Column(nullable = false)
    private int runsOffBat = 0;

    @Column(nullable = false)
    private int extraRuns = 0;

    @Column(nullable = false)
    private int totalRuns = 0;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 16)
    private ExtraType extraType = ExtraType.NONE;

    @Column(nullable = false)
    private boolean wicket = false;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 16)
    private WicketType wicketType = WicketType.NONE;

    @Column(length = 80)
    private String dismissedPlayer;

    @Column(nullable = false, length = 80)
    private String batterName;

    @Column(nullable = false, length = 80)
    private String nonStrikerName;

    @Column(nullable = false, length = 80)
    private String bowlerName;

    @Column(nullable = false, length = 12)
    private String badge; // "0", "1", "4", "6", "W", "WD", "NB", "1B", "1LB"

    @Column(nullable = false, length = 400)
    private String commentaryText;

    @Column(length = 500)
    private String aiCommentary;

    @Column(nullable = false, length = 16)
    private String commentaryStatus = "PENDING"; // PENDING | READY | FALLBACK

    // Scoreboard snapshot after this delivery
    @Column(nullable = false)
    private int teamScore;

    @Column(nullable = false)
    private int teamWickets;

    @Column(nullable = false, length = 16)
    private String oversDisplay;

    @Column(nullable = false)
    private double runRate;

    @Column(nullable = false)
    private boolean overCompleted = false;

    @Column(nullable = false)
    private boolean inningsCompleted = false;

    @Column(nullable = false)
    private Instant eventTimestamp = Instant.now();

    public BallEvent() {}

    public Long getId() { return id; }
    public String getMatchId() { return matchId; }
    public void setMatchId(String matchId) { this.matchId = matchId; }
    public long getSeq() { return seq; }
    public void setSeq(long seq) { this.seq = seq; }
    public int getCycleNumber() { return cycleNumber; }
    public void setCycleNumber(int cycleNumber) { this.cycleNumber = cycleNumber; }
    public int getInningsNumber() { return inningsNumber; }
    public void setInningsNumber(int inningsNumber) { this.inningsNumber = inningsNumber; }
    public int getOverNumber() { return overNumber; }
    public void setOverNumber(int overNumber) { this.overNumber = overNumber; }
    public int getBallInOver() { return ballInOver; }
    public void setBallInOver(int ballInOver) { this.ballInOver = ballInOver; }
    public boolean isLegalDelivery() { return legalDelivery; }
    public void setLegalDelivery(boolean legalDelivery) { this.legalDelivery = legalDelivery; }
    public int getRunsOffBat() { return runsOffBat; }
    public void setRunsOffBat(int runsOffBat) { this.runsOffBat = runsOffBat; }
    public int getExtraRuns() { return extraRuns; }
    public void setExtraRuns(int extraRuns) { this.extraRuns = extraRuns; }
    public int getTotalRuns() { return totalRuns; }
    public void setTotalRuns(int totalRuns) { this.totalRuns = totalRuns; }
    public ExtraType getExtraType() { return extraType; }
    public void setExtraType(ExtraType extraType) { this.extraType = extraType; }
    public boolean isWicket() { return wicket; }
    public void setWicket(boolean wicket) { this.wicket = wicket; }
    public WicketType getWicketType() { return wicketType; }
    public void setWicketType(WicketType wicketType) { this.wicketType = wicketType; }
    public String getDismissedPlayer() { return dismissedPlayer; }
    public void setDismissedPlayer(String dismissedPlayer) { this.dismissedPlayer = dismissedPlayer; }
    public String getBatterName() { return batterName; }
    public void setBatterName(String batterName) { this.batterName = batterName; }
    public String getNonStrikerName() { return nonStrikerName; }
    public void setNonStrikerName(String nonStrikerName) { this.nonStrikerName = nonStrikerName; }
    public String getBowlerName() { return bowlerName; }
    public void setBowlerName(String bowlerName) { this.bowlerName = bowlerName; }
    public String getBadge() { return badge; }
    public void setBadge(String badge) { this.badge = badge; }
    public String getCommentaryText() { return commentaryText; }
    public void setCommentaryText(String commentaryText) { this.commentaryText = commentaryText; }
    public String getAiCommentary() { return aiCommentary; }
    public void setAiCommentary(String aiCommentary) { this.aiCommentary = aiCommentary; }
    public String getCommentaryStatus() { return commentaryStatus; }
    public void setCommentaryStatus(String commentaryStatus) { this.commentaryStatus = commentaryStatus; }
    public int getTeamScore() { return teamScore; }
    public void setTeamScore(int teamScore) { this.teamScore = teamScore; }
    public int getTeamWickets() { return teamWickets; }
    public void setTeamWickets(int teamWickets) { this.teamWickets = teamWickets; }
    public String getOversDisplay() { return oversDisplay; }
    public void setOversDisplay(String oversDisplay) { this.oversDisplay = oversDisplay; }
    public double getRunRate() { return runRate; }
    public void setRunRate(double runRate) { this.runRate = runRate; }
    public boolean isOverCompleted() { return overCompleted; }
    public void setOverCompleted(boolean overCompleted) { this.overCompleted = overCompleted; }
    public boolean isInningsCompleted() { return inningsCompleted; }
    public void setInningsCompleted(boolean inningsCompleted) { this.inningsCompleted = inningsCompleted; }
    public Instant getEventTimestamp() { return eventTimestamp; }
    public void setEventTimestamp(Instant eventTimestamp) { this.eventTimestamp = eventTimestamp; }
}
