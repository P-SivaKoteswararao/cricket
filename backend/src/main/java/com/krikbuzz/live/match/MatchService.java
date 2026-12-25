package com.krikbuzz.live.match;

import com.krikbuzz.live.ball.BallEvent;
import com.krikbuzz.live.ball.BallEventDto;
import com.krikbuzz.live.ball.BallEventRepository;
import com.krikbuzz.live.exception.ResourceNotFoundException;
import com.krikbuzz.live.match.MatchDtos.*;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class MatchService {

    private final MatchRepository matchRepository;
    private final BattingStatRepository battingStatRepository;
    private final BowlingStatRepository bowlingStatRepository;
    private final BallEventRepository ballEventRepository;

    public MatchService(
            MatchRepository matchRepository,
            BattingStatRepository battingStatRepository,
            BowlingStatRepository bowlingStatRepository,
            BallEventRepository ballEventRepository
    ) {
        this.matchRepository = matchRepository;
        this.battingStatRepository = battingStatRepository;
        this.bowlingStatRepository = bowlingStatRepository;
        this.ballEventRepository = ballEventRepository;
    }

    @Transactional(readOnly = true)
    public List<MatchSummaryDto> getAllMatches(MatchStatus status) {
        List<Match> matches = status == null
                ? matchRepository.findAllByOrderByFeaturedDescUpdatedAtDesc()
                : matchRepository.findByStatusOrderByUpdatedAtDesc(status);
        return matches.stream().map(MatchSummaryDto::from).toList();
    }

    @Transactional(readOnly = true)
    public Match getMatchEntity(String matchId) {
        return matchRepository.findById(matchId)
                .orElseThrow(() -> new ResourceNotFoundException("Match not found: " + matchId));
    }

    @Transactional(readOnly = true)
    public MatchDetailDto getMatchDetail(String matchId) {
        Match match = getMatchEntity(matchId);
        List<BallEvent> recentEntities = ballEventRepository.findByMatchIdOrderBySeqDesc(
                matchId, PageRequest.of(0, 30)
        );
        List<BallEventDto> recentBalls = recentEntities.stream()
                .map(BallEventDto::from)
                .toList();

        List<InningsScorecardDto> scorecards = buildScorecards(match);

        BattingRowDto striker = findBatterRow(scorecards, match.getCurrentInnings(), match.getStrikerName());
        BattingRowDto nonStriker = findBatterRow(scorecards, match.getCurrentInnings(), match.getNonStrikerName());
        BowlingRowDto bowler = findBowlerRow(scorecards, match.getCurrentInnings(), match.getCurrentBowlerName());

        List<OverSummaryDto> overSummaries = buildOverSummaries(match);

        return new MatchDetailDto(
                MatchSummaryDto.from(match),
                striker,
                nonStriker,
                bowler,
                match.getPartnershipRuns(),
                match.getPartnershipBalls(),
                match.getTotalFours(),
                match.getTotalSixes(),
                match.getExtrasTotal(),
                match.getCurrentOverRuns(),
                match.getCurrentOverLegalBalls(),
                recentBalls,
                overSummaries,
                scorecards
        );
    }

    @Transactional(readOnly = true)
    public List<InningsScorecardDto> getScorecards(String matchId) {
        Match match = getMatchEntity(matchId);
        return buildScorecards(match);
    }

    @Transactional(readOnly = true)
    public List<OverSummaryDto> getOverSummaries(String matchId) {
        Match match = getMatchEntity(matchId);
        return buildOverSummaries(match);
    }

    private List<InningsScorecardDto> buildScorecards(Match match) {
        List<InningsScorecardDto> result = new ArrayList<>();
        for (int inn = 1; inn <= 2; inn++) {
            List<BattingStat> batters = battingStatRepository
                    .findByMatchIdAndCycleNumberAndInningsNumberOrderByBattingOrderAsc(
                            match.getId(), match.getCycleNumber(), inn
                    );
            List<BowlingStat> bowlers = bowlingStatRepository
                    .findByMatchIdAndCycleNumberAndInningsNumberOrderByBowlingOrderAsc(
                            match.getId(), match.getCycleNumber(), inn
                    );

            int runs = inn == 1 ? match.getInnings1Runs() : match.getInnings2Runs();
            int wickets = inn == 1 ? match.getInnings1Wickets() : match.getInnings2Wickets();
            int legalBalls = inn == 1 ? match.getInnings1LegalBalls() : match.getInnings2LegalBalls();

            if (batters.isEmpty() && bowlers.isEmpty() && inn == 2 && match.getCurrentInnings() == 1) {
                continue;
            }

            result.add(new InningsScorecardDto(
                    inn,
                    inn == 1 ? match.getTeamAName() : match.getTeamBName(),
                    inn == 1 ? match.getTeamAShortName() : match.getTeamBShortName(),
                    inn == 1 ? match.getTeamBName() : match.getTeamAName(),
                    inn == 1 ? match.getTeamBShortName() : match.getTeamAShortName(),
                    runs,
                    wickets,
                    Match.formatOvers(legalBalls),
                    Match.computeRunRate(runs, legalBalls),
                    batters.stream().map(BattingRowDto::from).toList(),
                    bowlers.stream().map(BowlingRowDto::from).toList()
            ));
        }
        return result;
    }

    private List<OverSummaryDto> buildOverSummaries(Match match) {
        List<BallEvent> balls = ballEventRepository.findByMatchIdAndCycleNumberAndInningsNumberOrderBySeqDesc(
                match.getId(), match.getCycleNumber(), match.getCurrentInnings(), PageRequest.of(0, 120)
        );
        Map<Integer, List<BallEvent>> byOver = balls.stream()
                .collect(Collectors.groupingBy(
                        BallEvent::getOverNumber,
                        () -> new TreeMap<>(Comparator.reverseOrder()),
                        Collectors.toList()
                ));

        List<OverSummaryDto> summaries = new ArrayList<>();
        for (Map.Entry<Integer, List<BallEvent>> entry : byOver.entrySet()) {
            List<BallEvent> overBalls = entry.getValue().stream()
                    .sorted(Comparator.comparingLong(BallEvent::getSeq))
                    .toList();
            int runs = overBalls.stream().mapToInt(BallEvent::getTotalRuns).sum();
            int wickets = (int) overBalls.stream().filter(BallEvent::isWicket).count();
            BallEvent last = overBalls.get(overBalls.size() - 1);
            summaries.add(new OverSummaryDto(
                    match.getCurrentInnings(),
                    entry.getKey(),
                    entry.getKey() + 1,
                    runs,
                    wickets,
                    last.getBowlerName(),
                    overBalls.stream().map(BallEvent::getBadge).toList(),
                    last.getTeamScore(),
                    last.getTeamWickets()
            ));
        }
        return summaries;
    }

    private BattingRowDto findBatterRow(List<InningsScorecardDto> scorecards, int innings, String name) {
        if (name == null) return null;
        return scorecards.stream()
                .filter(s -> s.inningsNumber() == innings)
                .flatMap(s -> s.batters().stream())
                .filter(b -> b.playerName().equals(name))
                .findFirst()
                .orElse(null);
    }

    private BowlingRowDto findBowlerRow(List<InningsScorecardDto> scorecards, int innings, String name) {
        if (name == null) return null;
        return scorecards.stream()
                .filter(s -> s.inningsNumber() == innings)
                .flatMap(s -> s.bowlers().stream())
                .filter(b -> b.bowlerName().equals(name))
                .findFirst()
                .orElse(null);
    }
}
