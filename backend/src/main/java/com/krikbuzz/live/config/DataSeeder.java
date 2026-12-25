package com.krikbuzz.live.config;

import com.krikbuzz.live.chat.ChatMessage;
import com.krikbuzz.live.chat.ChatMessageRepository;
import com.krikbuzz.live.match.*;
import com.krikbuzz.live.simulator.BallOutcomeGenerator;
import com.krikbuzz.live.simulator.MatchScoringService;
import com.krikbuzz.live.user.Role;
import com.krikbuzz.live.user.User;
import com.krikbuzz.live.user.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

@Component
public class DataSeeder implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataSeeder.class);

    private final UserRepository userRepository;
    private final MatchRepository matchRepository;
    private final BattingStatRepository battingStatRepository;
    private final BowlingStatRepository bowlingStatRepository;
    private final ChatMessageRepository chatMessageRepository;
    private final PasswordEncoder passwordEncoder;
    private final MatchScoringService scoringService;
    private final BallOutcomeGenerator outcomeGenerator;
    private final AppProperties appProperties;

    public DataSeeder(
            UserRepository userRepository,
            MatchRepository matchRepository,
            BattingStatRepository battingStatRepository,
            BowlingStatRepository bowlingStatRepository,
            ChatMessageRepository chatMessageRepository,
            PasswordEncoder passwordEncoder,
            MatchScoringService scoringService,
            BallOutcomeGenerator outcomeGenerator,
            AppProperties appProperties
    ) {
        this.userRepository = userRepository;
        this.matchRepository = matchRepository;
        this.battingStatRepository = battingStatRepository;
        this.bowlingStatRepository = bowlingStatRepository;
        this.chatMessageRepository = chatMessageRepository;
        this.passwordEncoder = passwordEncoder;
        this.scoringService = scoringService;
        this.outcomeGenerator = outcomeGenerator;
        this.appProperties = appProperties;
    }

    @Override
    public void run(String... args) {
        seedUsers();
        seedMatches();
    }

    private void seedUsers() {
        ensureUser("admin", "admin@krikbuzz.live", "Admin@123", "Match Administrator", Role.ADMIN, 0, 0, 0);
        User fan = ensureUser("viratfan", "viratfan@krikbuzz.live", "Fan@123", "Aarav Sharma", Role.FAN, 63, 5, 8);
        ensureUser("cricket_pro", "pro@krikbuzz.live", "Fan@123", "Priya Nair", Role.FAN, 96, 8, 11);
        ensureUser("yorker_king", "yorker@krikbuzz.live", "Fan@123", "Rohan Verma", Role.FAN, 83, 7, 10);
        ensureUser("coverdrive", "cover@krikbuzz.live", "Fan@123", "Meera Iyer", Role.FAN, 76, 6, 9);
        ensureUser("six_machine", "sixer@krikbuzz.live", "Fan@123", "Kabir Mehta", Role.FAN, 52, 4, 7);
        ensureUser("spin_wizard", "spin@krikbuzz.live", "Fan@123", "Ananya Das", Role.FAN, 43, 3, 6);
        log.info("Users ready. Demo fan={}, admin=admin@krikbuzz.live", fan.getEmail());
    }

    private User ensureUser(
            String username, String email, String rawPassword, String displayName,
            Role role, int points, int correct, int total
    ) {
        return userRepository.findByEmailIgnoreCase(email).orElseGet(() -> {
            User u = new User(username, email, passwordEncoder.encode(rawPassword), displayName, role);
            u.setTotalPoints(points);
            u.setCorrectPredictions(correct);
            u.setTotalPredictions(total);
            return userRepository.save(u);
        });
    }

    private void seedMatches() {
        // 1. Mandatory Demo Match (id = "demo")
        if (!matchRepository.existsById("demo")) {
            Match demo = new Match();
            demo.setId("demo");
            demo.setTitle("India XI vs Australia XI");
            demo.setSeriesName("Krikbuzz Champions Trophy · Live Showcase");
            demo.setVenue("Melbourne Cricket Ground");
            demo.setFormat(MatchFormat.T20);
            demo.setStatus(MatchStatus.LIVE);
            demo.setOversPerInnings(appProperties.getSimulator().getOversPerInnings());
            demo.setFeatured(true);
            demo.setSimulationEnabled(appProperties.getSimulator().isAutoStart());
            demo.setTeamAName("India XI");
            demo.setTeamAShortName("IND");
            demo.setTeamAColor("#1D4ED8");
            demo.setTeamBName("Australia XI");
            demo.setTeamBShortName("AUS");
            demo.setTeamBColor("#EAB308");
            demo.setTossSummary("India XI won the toss and elected to bat first");
            demo.setStatusText("IND batting · Live ball-by-ball simulation");
            demo.setScheduledAt(Instant.now().minus(10, ChronoUnit.MINUTES));
            matchRepository.save(demo);

            scoringService.initializeInnings(demo, 1);

            // Seed 14 initial deliveries (~2.2 overs) so the live centre is vibrant immediately on first open
            for (int i = 0; i < 14; i++) {
                scoringService.applyBall("demo", outcomeGenerator.generate(i / 6, demo.getOversPerInnings()));
            }
            seedDemoChat();
            log.info("Seeded live demo match with 14 opening deliveries.");
        }

        // 2. Recent Completed Match 1
        if (!matchRepository.existsById("rcb-csk-t20")) {
            Match m = new Match();
            m.setId("rcb-csk-t20");
            m.setTitle("Royal Strikers vs Chennai Kings");
            m.setSeriesName("Premier T20 League · Match 42");
            m.setVenue("M. Chinnaswamy Stadium, Bengaluru");
            m.setFormat(MatchFormat.T20);
            m.setStatus(MatchStatus.COMPLETED);
            m.setOversPerInnings(20);
            m.setFeatured(false);
            m.setSimulationEnabled(false);
            m.setTeamAName("Royal Strikers");
            m.setTeamAShortName("RST");
            m.setTeamAColor("#DC2626");
            m.setTeamBName("Chennai Kings");
            m.setTeamBShortName("CKG");
            m.setTeamBColor("#F59E0B");
            m.setInnings1Runs(194);
            m.setInnings1Wickets(6);
            m.setInnings1LegalBalls(120);
            m.setInnings2Runs(182);
            m.setInnings2Wickets(8);
            m.setInnings2LegalBalls(120);
            m.setCurrentInnings(2);
            m.setTotalFours(28);
            m.setTotalSixes(14);
            m.setExtrasTotal(19);
            m.setTossSummary("Chennai Kings won the toss and opted to bowl");
            m.setStatusText("Royal Strikers won by 12 runs");
            m.setScheduledAt(Instant.now().minus(1, ChronoUnit.DAYS));
            matchRepository.save(m);

            BattingStat b1 = new BattingStat("rcb-csk-t20", 1, 1, "K. Rahul", 1);
            b1.setRuns(74); b1.setBalls(46); b1.setFours(8); b1.setSixes(3); b1.setOut(true); b1.setDismissalText("c deep cover b R. Jadeja");
            BattingStat b2 = new BattingStat("rcb-csk-t20", 1, 1, "G. Maxwell", 2);
            b2.setRuns(51); b2.setBalls(26); b2.setFours(4); b2.setSixes(4); b2.setOut(false); b2.setDismissalText("not out");
            battingStatRepository.save(b1);
            battingStatRepository.save(b2);

            BowlingStat bw1 = new BowlingStat("rcb-csk-t20", 1, 1, "M. Pathirana", 1);
            bw1.setLegalBalls(24); bw1.setRunsConceded(34); bw1.setWickets(3);
            bowlingStatRepository.save(bw1);
        }

        // 3. Recent Completed Match 2
        if (!matchRepository.existsById("eng-sa-odi")) {
            Match m = new Match();
            m.setId("eng-sa-odi");
            m.setTitle("England Lions vs Proteas XI");
            m.setSeriesName("International ODI Series · 2nd ODI");
            m.setVenue("Lord's Cricket Ground, London");
            m.setFormat(MatchFormat.ODI);
            m.setStatus(MatchStatus.COMPLETED);
            m.setOversPerInnings(50);
            m.setFeatured(false);
            m.setSimulationEnabled(false);
            m.setTeamAName("England Lions");
            m.setTeamAShortName("ENG");
            m.setTeamAColor("#0F172A");
            m.setTeamBName("Proteas XI");
            m.setTeamBShortName("RSA");
            m.setTeamBColor("#15803D");
            m.setInnings1Runs(287);
            m.setInnings1Wickets(8);
            m.setInnings1LegalBalls(300);
            m.setInnings2Runs(290);
            m.setInnings2Wickets(5);
            m.setInnings2LegalBalls(289);
            m.setCurrentInnings(2);
            m.setTotalFours(41);
            m.setTotalSixes(11);
            m.setExtrasTotal(24);
            m.setTossSummary("England Lions won the toss and elected to bat");
            m.setStatusText("Proteas XI won by 5 wickets (11 balls left)");
            m.setScheduledAt(Instant.now().minus(2, ChronoUnit.DAYS));
            matchRepository.save(m);
        }

        // 4. Upcoming Match 1
        if (!matchRepository.existsById("ind-nz-t20")) {
            Match m = new Match();
            m.setId("ind-nz-t20");
            m.setTitle("Blue Hawks vs Kiwi Thunder");
            m.setSeriesName("Trans-Continental T20 Cup · Semi-Final");
            m.setVenue("Eden Gardens, Kolkata");
            m.setFormat(MatchFormat.T20);
            m.setStatus(MatchStatus.UPCOMING);
            m.setOversPerInnings(20);
            m.setTeamAName("Blue Hawks");
            m.setTeamAShortName("BHK");
            m.setTeamAColor("#0284C7");
            m.setTeamBName("Kiwi Thunder");
            m.setTeamBShortName("KWT");
            m.setTeamBColor("#1E293B");
            m.setStatusText("Starts in 4 hours");
            m.setTossSummary("Toss scheduled 30 minutes before start");
            m.setScheduledAt(Instant.now().plus(4, ChronoUnit.HOURS));
            matchRepository.save(m);
        }

        // 5. Upcoming Match 2
        if (!matchRepository.existsById("pak-sl-t20")) {
            Match m = new Match();
            m.setId("pak-sl-t20");
            m.setTitle("Green Stallions vs Island Royals");
            m.setSeriesName("Asia T20 Championship · Group B");
            m.setVenue("Dubai International Stadium");
            m.setFormat(MatchFormat.T20);
            m.setStatus(MatchStatus.UPCOMING);
            m.setOversPerInnings(20);
            m.setTeamAName("Green Stallions");
            m.setTeamAShortName("GST");
            m.setTeamAColor("#059669");
            m.setTeamBName("Island Royals");
            m.setTeamBShortName("ISR");
            m.setTeamBColor("#1D4ED8");
            m.setStatusText("Starts tomorrow · 19:30 IST");
            m.setTossSummary("Pitch expected to assist pacers early");
            m.setScheduledAt(Instant.now().plus(1, ChronoUnit.DAYS));
            matchRepository.save(m);
        }
    }

    private void seedDemoChat() {
        if (chatMessageRepository.countByMatchId("demo") > 0) return;
        userRepository.findByUsernameIgnoreCase("cricket_pro").ifPresent(u ->
                chatMessageRepository.save(new ChatMessage("demo", u.getId(), u.getUsername(), u.getDisplayName(), u.getRole().name(),
                        "What an electric start at the MCG! Predicting 11+ runs for the next over."))
        );
        userRepository.findByUsernameIgnoreCase("yorker_king").ifPresent(u ->
                chatMessageRepository.save(new ChatMessage("demo", u.getId(), u.getUsername(), u.getDisplayName(), u.getRole().name(),
                        "Bowling attack looks sharp today—going safe with 6-10 runs."))
        );
        userRepository.findByUsernameIgnoreCase("coverdrive").ifPresent(u ->
                chatMessageRepository.save(new ChatMessage("demo", u.getId(), u.getUsername(), u.getDisplayName(), u.getRole().name(),
                        "Love the real-time ball commentary here! Who do you think takes top scorer?"))
        );
    }
}
