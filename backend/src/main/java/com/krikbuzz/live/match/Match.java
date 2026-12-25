package com.krikbuzz.live.match;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "matches")
public class Match {

    @Id
    @Column(length = 64)
    private String id;

    @Column(nullable = false, length = 140)
    private String title;

    @Column(nullable = false, length = 140)
    private String seriesName;

    @Column(nullable = false, length = 140)
    private String venue;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 16)
    private MatchFormat format = MatchFormat.T20;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 24)
    private MatchStatus status = MatchStatus.UPCOMING;

    @Column(nullable = false)
    private int oversPerInnings = 20;

    @Column(nullable = false)
    private boolean featured = false;

    @Column(nullable = false)
    private boolean simulationEnabled = false;

    @Column(nullable = false, length = 60)
    private String teamAName;

    @Column(nullable = false, length = 10)
    private String teamAShortName;

    @Column(nullable = false, length = 16)
    private String teamAColor = "#101B35";

    @Column(nullable = false, length = 60)
    private String teamBName;

    @Column(nullable = false, length = 10)
    private String teamBShortName;

    @Column(nullable = false, length = 16)
    private String teamBColor = "#00A86B";

    // Innings 1 state
    @Column(nullable = false)
    private int innings1Runs = 0;
    @Column(nullable = false)
    private int innings1Wickets = 0;
    @Column(nullable = false)
    private int innings1LegalBalls = 0;

    // Innings 2 state
    @Column(nullable = false)
    private int innings2Runs = 0;
    @Column(nullable = false)
    private int innings2Wickets = 0;
    @Column(nullable = false)
    private int innings2LegalBalls = 0;

    @Column(nullable = false)
    private int currentInnings = 1; // 1 = teamA batting, 2 = teamB batting

    @Column(nullable = false)
    private int cycleNumber = 1;

    @Column(nullable = false)
    private int currentOverRuns = 0;

    @Column(nullable = false)
    private int currentOverLegalBalls = 0;

    @Column(nullable = false)
    private long lastSeq = 0L;

    @Column(length = 80)
    private String strikerName;

    @Column(length = 80)
    private String nonStrikerName;

    @Column(length = 80)
    private String currentBowlerName;

    @Column(nullable = false)
    private int partnershipRuns = 0;

    @Column(nullable = false)
    private int partnershipBalls = 0;

    @Column(nullable = false)
    private int totalFours = 0;

    @Column(nullable = false)
    private int totalSixes = 0;

    @Column(nullable = false)
    private int extrasTotal = 0;

    @Column(length = 200)
    private String tossSummary;

    @Column(length = 240)
    private String statusText;

    @Column
    private Instant scheduledAt;

    @Column(nullable = false)
    private Instant updatedAt = Instant.now();

    public Match() {}

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getSeriesName() { return seriesName; }
    public void setSeriesName(String seriesName) { this.seriesName = seriesName; }
    public String getVenue() { return venue; }
    public void setVenue(String venue) { this.venue = venue; }
    public MatchFormat getFormat() { return format; }
    public void setFormat(MatchFormat format) { this.format = format; }
    public MatchStatus getStatus() { return status; }
    public void setStatus(MatchStatus status) { this.status = status; }
    public int getOversPerInnings() { return oversPerInnings; }
    public void setOversPerInnings(int oversPerInnings) { this.oversPerInnings = oversPerInnings; }
    public boolean isFeatured() { return featured; }
    public void setFeatured(boolean featured) { this.featured = featured; }
    public boolean isSimulationEnabled() { return simulationEnabled; }
    public void setSimulationEnabled(boolean simulationEnabled) { this.simulationEnabled = simulationEnabled; }
    public String getTeamAName() { return teamAName; }
    public void setTeamAName(String teamAName) { this.teamAName = teamAName; }
    public String getTeamAShortName() { return teamAShortName; }
    public void setTeamAShortName(String teamAShortName) { this.teamAShortName = teamAShortName; }
    public String getTeamAColor() { return teamAColor; }
    public void setTeamAColor(String teamAColor) { this.teamAColor = teamAColor; }
    public String getTeamBName() { return teamBName; }
    public void setTeamBName(String teamBName) { this.teamBName = teamBName; }
    public String getTeamBShortName() { return teamBShortName; }
    public void setTeamBShortName(String teamBShortName) { this.teamBShortName = teamBShortName; }
    public String getTeamBColor() { return teamBColor; }
    public void setTeamBColor(String teamBColor) { this.teamBColor = teamBColor; }
    public int getInnings1Runs() { return innings1Runs; }
    public void setInnings1Runs(int innings1Runs) { this.innings1Runs = innings1Runs; }
    public int getInnings1Wickets() { return innings1Wickets; }
    public void setInnings1Wickets(int innings1Wickets) { this.innings1Wickets = innings1Wickets; }
    public int getInnings1LegalBalls() { return innings1LegalBalls; }
    public void setInnings1LegalBalls(int innings1LegalBalls) { this.innings1LegalBalls = innings1LegalBalls; }
    public int getInnings2Runs() { return innings2Runs; }
    public void setInnings2Runs(int innings2Runs) { this.innings2Runs = innings2Runs; }
    public int getInnings2Wickets() { return innings2Wickets; }
    public void setInnings2Wickets(int innings2Wickets) { this.innings2Wickets = innings2Wickets; }
    public int getInnings2LegalBalls() { return innings2LegalBalls; }
    public void setInnings2LegalBalls(int innings2LegalBalls) { this.innings2LegalBalls = innings2LegalBalls; }
    public int getCurrentInnings() { return currentInnings; }
    public void setCurrentInnings(int currentInnings) { this.currentInnings = currentInnings; }
    public int getCycleNumber() { return cycleNumber; }
    public void setCycleNumber(int cycleNumber) { this.cycleNumber = cycleNumber; }
    public int getCurrentOverRuns() { return currentOverRuns; }
    public void setCurrentOverRuns(int currentOverRuns) { this.currentOverRuns = currentOverRuns; }
    public int getCurrentOverLegalBalls() { return currentOverLegalBalls; }
    public void setCurrentOverLegalBalls(int currentOverLegalBalls) { this.currentOverLegalBalls = currentOverLegalBalls; }
    public long getLastSeq() { return lastSeq; }
    public void setLastSeq(long lastSeq) { this.lastSeq = lastSeq; }
    public String getStrikerName() { return strikerName; }
    public void setStrikerName(String strikerName) { this.strikerName = strikerName; }
    public String getNonStrikerName() { return nonStrikerName; }
    public void setNonStrikerName(String nonStrikerName) { this.nonStrikerName = nonStrikerName; }
    public String getCurrentBowlerName() { return currentBowlerName; }
    public void setCurrentBowlerName(String currentBowlerName) { this.currentBowlerName = currentBowlerName; }
    public int getPartnershipRuns() { return partnershipRuns; }
    public void setPartnershipRuns(int partnershipRuns) { this.partnershipRuns = partnershipRuns; }
    public int getPartnershipBalls() { return partnershipBalls; }
    public void setPartnershipBalls(int partnershipBalls) { this.partnershipBalls = partnershipBalls; }
    public int getTotalFours() { return totalFours; }
    public void setTotalFours(int totalFours) { this.totalFours = totalFours; }
    public int getTotalSixes() { return totalSixes; }
    public void setTotalSixes(int totalSixes) { this.totalSixes = totalSixes; }
    public int getExtrasTotal() { return extrasTotal; }
    public void setExtrasTotal(int extrasTotal) { this.extrasTotal = extrasTotal; }
    public String getTossSummary() { return tossSummary; }
    public void setTossSummary(String tossSummary) { this.tossSummary = tossSummary; }
    public String getStatusText() { return statusText; }
    public void setStatusText(String statusText) { this.statusText = statusText; }
    public Instant getScheduledAt() { return scheduledAt; }
    public void setScheduledAt(Instant scheduledAt) { this.scheduledAt = scheduledAt; }
    public Instant getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Instant updatedAt) { this.updatedAt = updatedAt; }

    public int getActiveRuns() {
        return currentInnings == 1 ? innings1Runs : innings2Runs;
    }

    public int getActiveWickets() {
        return currentInnings == 1 ? innings1Wickets : innings2Wickets;
    }

    public int getActiveLegalBalls() {
        return currentInnings == 1 ? innings1LegalBalls : innings2LegalBalls;
    }

    public String getActiveBattingTeamShort() {
        return currentInnings == 1 ? teamAShortName : teamBShortName;
    }

    public String getActiveBattingTeamName() {
        return currentInnings == 1 ? teamAName : teamBName;
    }

    public String getActiveBowlingTeamShort() {
        return currentInnings == 1 ? teamBShortName : teamAShortName;
    }

    public String getActiveBowlingTeamName() {
        return currentInnings == 1 ? teamBName : teamAName;
    }

    public static String formatOvers(int legalBalls) {
        return (legalBalls / 6) + "." + (legalBalls % 6);
    }

    public static double computeRunRate(int runs, int legalBalls) {
        if (legalBalls <= 0) return 0.0;
        double overs = legalBalls / 6.0;
        return Math.round((runs / overs) * 100.0) / 100.0;
    }
}
