package com.krikbuzz.live.ai;

import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;

@Component
public class FallbackGroundedAiProvider implements AiProvider {

    private static final List<Pattern> ABUSIVE_PATTERNS = List.of(
            Pattern.compile("\\b(fuck\\w*|shit\\w*|bitch\\w*|asshole\\w*|bastard\\w*|dickhead\\w*|cunt\\w*|whore\\w*|slut\\w*)\\b", Pattern.CASE_INSENSITIVE),
            Pattern.compile("\\b(kill\\s+yourself|kys|i\\s+will\\s+kill\\s+you|die\\s+loser|hope\\s+you\\s+die)\\b", Pattern.CASE_INSENSITIVE),
            Pattern.compile("\\b(idiot|moron|stupid\\s+cheat|trash\\s+scum|loser\\s+dog|hate\\s+you\\s+all)\\b", Pattern.CASE_INSENSITIVE),
            Pattern.compile("\\b(madarchod|behenchod|bhosdike|chutiya|gaandu|harami)\\b", Pattern.CASE_INSENSITIVE),
            Pattern.compile("\\b(nigga\\w*|nigger\\w*|faggot\\w*|retard\\w*)\\b", Pattern.CASE_INSENSITIVE)
    );

    private static final List<Pattern> SPAM_PATTERNS = List.of(
            Pattern.compile("https?://\\S{6,}.*(crypto|casino|betting|free\\s*cash|telegram)", Pattern.CASE_INSENSITIVE),
            Pattern.compile("\\b(buy\\s+followers|free\\s+money\\s+now|dm\\s+for\\s+fixed\\s+match)\\b", Pattern.CASE_INSENSITIVE)
    );

    @Override
    public String getProviderName() {
        return "grounded-local";
    }

    @Override
    public boolean isAvailable() {
        return true;
    }

    @Override
    public String generateCommentary(String prompt) {
        if (prompt == null || prompt.isBlank()) {
            return "Sharp cricket out in the middle as both sides battle for momentum.";
        }
        String lower = prompt.toLowerCase(Locale.ROOT);
        if (lower.contains("wicket")) {
            return "Big moment in the contest! Pressure builds and the fielding side erupts as a crucial breakthrough shifts momentum.";
        }
        if (lower.contains("badge=6") || lower.contains("six")) {
            return "Clean strike right off the sweet spot! That soared into the stands and keeps the run rate climbing.";
        }
        if (lower.contains("badge=4") || lower.contains("four")) {
            return "Cracking timing! Found the gap with ease and raced across the lush outfield for four.";
        }
        if (lower.contains("wide")) {
            return "Just loses line slightly and concedes a bonus run. The batter stays calm and watches the extra tick onto the board.";
        }
        if (lower.contains("no_ball") || lower.contains("no ball")) {
            return "Costly overstep from the bowler! Free run added and the batting side keeps the pressure firmly on.";
        }
        if (lower.contains("runs=0") || lower.contains("dot")) {
            return "Disciplined line and length! Builds quiet pressure by denying any easy scoring outlet.";
        }
        return "Smart strike rotation keeps the scoreboard ticking and forces the captain to rethink the field.";
    }

    @Override
    public ModerationResult moderateMessage(String message) {
        if (message == null || message.isBlank()) {
            return ModerationResult.reject("EMPTY", "Message cannot be empty.");
        }
        String trimmed = message.trim();
        for (Pattern pattern : ABUSIVE_PATTERNS) {
            if (pattern.matcher(trimmed).find()) {
                return ModerationResult.reject(
                        "ABUSIVE_LANGUAGE",
                        "Your message was blocked by Krikbuzz AI moderation because it contains abusive, hateful, or disrespectful language. Please keep the chat welcoming for all fans."
                );
            }
        }
        for (Pattern pattern : SPAM_PATTERNS) {
            if (pattern.matcher(trimmed).find()) {
                return ModerationResult.reject(
                        "SPAM",
                        "Your message was blocked because it looks like spam or promotional betting content."
                );
            }
        }
        if (trimmed.length() >= 18) {
            long letters = trimmed.chars().filter(Character::isLetter).count();
            long uppers = trimmed.chars().filter(Character::isUpperCase).count();
            if (letters >= 15 && (double) uppers / letters > 0.92) {
                return ModerationResult.reject(
                        "SHOUTING",
                        "Please avoid posting long messages in all capital letters."
                );
            }
        }
        return ModerationResult.ok();
    }

    @Override
    public String answerMatchQuestion(String systemPrompt, String userQuestion, MatchContextSnapshot s) {
        String q = userQuestion.toLowerCase(Locale.ROOT).trim();

        if (containsAny(q, "top scorer", "highest scorer", "most runs", "leading scorer", "best batter", "best batsman")) {
            if (s.topScorer() == null) {
                return "No batting statistics are recorded yet for " + s.title() + ".";
            }
            var t = s.topScorer();
            return String.format("%s is the top scorer for %s with %d runs off %d balls (SR %.1f, %d fours, %d sixes).",
                    t.name(), s.battingTeam(), t.runs(), t.balls(), t.strikeRate(), t.fours(), t.sixes());
        }

        if (containsAny(q, "required run rate", "rrr", "target", "need to win", "chasing")) {
            if (s.currentInnings() == 2 && s.target() != null) {
                int needed = Math.max(0, s.target() - s.score());
                return String.format("%s are chasing a target of %d (currently %d/%d in %s overs). They need %d more runs with a required run rate of %.2f.",
                        s.battingTeam(), s.target(), s.score(), s.wickets(), s.overs(), needed,
                        s.requiredRunRate() != null ? s.requiredRunRate() : 0.0);
            }
            return String.format("We are currently in the 1st innings (%s: %d/%d in %s overs). No target has been set yet.",
                    s.battingTeam(), s.score(), s.wickets(), s.overs());
        }

        if (containsAny(q, "run rate", "crr", "scoring rate", "rpo")) {
            return String.format("The current run rate for %s is %.2f runs per over (%d/%d in %s overs).",
                    s.battingTeam(), s.runRate(), s.score(), s.wickets(), s.overs());
        }

        if (containsAny(q, "wicket", "out", "fallen", "how many wickets")) {
            return String.format("%s have lost %d wicket(s) so far in innings %d (%d/%d in %s overs).",
                    s.battingTeam(), s.wickets(), s.currentInnings(), s.score(), s.wickets(), s.overs());
        }

        if (containsAny(q, "previous over", "last over", "earlier over")) {
            if (s.previousOver() == null) {
                return "No previous over has been completed yet in the current innings.";
            }
            var o = s.previousOver();
            return String.format("In Over %d (bowled by %s), %s scored %d run(s) and lost %d wicket(s). Sequence: %s.",
                    o.displayOver(), o.bowler(), s.battingTeam(), o.runs(), o.wickets(), String.join(" · ", o.balls()));
        }

        if (containsAny(q, "this over", "current over")) {
            if (s.currentOver() == null) {
                return "The current over is just about to begin.";
            }
            var o = s.currentOver();
            return String.format("In the ongoing Over %d (bowled by %s), %d run(s) and %d wicket(s) so far: %s.",
                    o.displayOver(), o.bowler(), o.runs(), o.wickets(), String.join(" · ", o.balls()));
        }

        if (containsAny(q, "boundar", "four", "six", "4s", "6s")) {
            int total = s.totalFours() + s.totalSixes();
            return String.format("There have been %d total boundaries in the match so far: %d fours and %d sixes (plus %d extras).",
                    total, s.totalFours(), s.totalSixes(), s.extrasTotal());
        }

        if (containsAny(q, "top bowler", "best bowler", "most wickets", "bowling")) {
            if (s.topBowler() == null) {
                return "No bowling statistics are recorded yet.";
            }
            var b = s.topBowler();
            return String.format("%s leads the bowling attack with %d wicket(s) for %d runs in %s overs (economy %.2f).",
                    b.name(), b.wickets(), b.runs(), b.overs(), b.economy());
        }

        if (containsAny(q, "partnership", "crease", "batting now", "striker")) {
            return String.format("%s and %s are at the crease with an unbroken partnership of %d runs off %d balls. %s is bowling.",
                    s.striker() != null ? s.striker() : "N/A",
                    s.nonStriker() != null ? s.nonStriker() : "N/A",
                    s.partnershipRuns(),
                    s.partnershipBalls(),
                    s.currentBowler() != null ? s.currentBowler() : "N/A");
        }

        if (containsAny(q, "extra", "wide", "no ball")) {
            return String.format("There have been %d extras conceded so far in this match.", s.extrasTotal());
        }

        if (containsAny(q, "score", "status", "summary", "happening", "update")) {
            String base = String.format("%s: %s are %d/%d in %s overs (CRR %.2f). Status: %s.",
                    s.title(), s.battingTeam(), s.score(), s.wickets(), s.overs(), s.runRate(), s.statusText());
            if (s.topScorer() != null) {
                base += String.format(" Top scorer: %s (%d off %d).",
                        s.topScorer().name(), s.topScorer().runs(), s.topScorer().balls());
            }
            if (!s.recentBalls().isEmpty()) {
                base += " Recent balls: " + String.join(" ", s.recentBalls()) + ".";
            }
            return base;
        }

        return String.format("Based on live PostgreSQL match data for %s: %s are %d/%d in %s overs (CRR %.2f), %d fours & %d sixes hit, partnership %d (%d). Try asking about top scorer, run rate, wickets fallen, previous over, boundaries, or top bowler!",
                s.title(), s.battingTeam(), s.score(), s.wickets(), s.overs(), s.runRate(),
                s.totalFours(), s.totalSixes(), s.partnershipRuns(), s.partnershipBalls());
    }

    private boolean containsAny(String text, String... keywords) {
        for (String kw : keywords) {
            if (text.contains(kw)) return true;
        }
        return false;
    }
}
