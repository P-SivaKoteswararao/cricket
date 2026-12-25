package com.krikbuzz.live.leaderboard;

import com.krikbuzz.live.leaderboard.LeaderboardDtos.LeaderboardEntryDto;
import com.krikbuzz.live.leaderboard.LeaderboardDtos.LeaderboardResponseDto;
import com.krikbuzz.live.user.Role;
import com.krikbuzz.live.user.User;
import com.krikbuzz.live.user.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
public class LeaderboardService {

    private final UserRepository userRepository;

    public LeaderboardService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Transactional(readOnly = true)
    public LeaderboardResponseDto getLeaderboard(String currentUserEmail, int limit) {
        List<User> ranked = userRepository.findAllRanked().stream()
                .filter(u -> u.getRole() == Role.FAN || u.getTotalPredictions() > 0)
                .toList();

        List<LeaderboardEntryDto> allEntries = new ArrayList<>();
        LeaderboardEntryDto currentUserEntry = null;

        for (int i = 0; i < ranked.size(); i++) {
            User u = ranked.get(i);
            boolean isCurrent = currentUserEmail != null && u.getEmail().equalsIgnoreCase(currentUserEmail);
            double accuracy = u.getTotalPredictions() > 0
                    ? Math.round((u.getCorrectPredictions() * 1000.0) / u.getTotalPredictions()) / 10.0
                    : 0.0;
            LeaderboardEntryDto entry = new LeaderboardEntryDto(
                    i + 1,
                    u.getId(),
                    u.getUsername(),
                    u.getDisplayName(),
                    u.getTotalPoints(),
                    u.getCorrectPredictions(),
                    u.getTotalPredictions(),
                    accuracy,
                    isCurrent
            );
            allEntries.add(entry);
            if (isCurrent) {
                currentUserEntry = entry;
            }
        }

        // If current user is an admin with 0 predictions, check if they exist so UI can still show them cleanly
        if (currentUserEntry == null && currentUserEmail != null) {
            User me = userRepository.findByEmailIgnoreCase(currentUserEmail).orElse(null);
            if (me != null) {
                currentUserEntry = new LeaderboardEntryDto(
                        ranked.size() + 1,
                        me.getId(),
                        me.getUsername(),
                        me.getDisplayName(),
                        me.getTotalPoints(),
                        me.getCorrectPredictions(),
                        me.getTotalPredictions(),
                        0.0,
                        true
                );
            }
        }

        int safeLimit = Math.max(1, Math.min(limit, 100));
        List<LeaderboardEntryDto> topEntries = allEntries.subList(0, Math.min(safeLimit, allEntries.size()));
        List<LeaderboardEntryDto> podium = allEntries.subList(0, Math.min(3, allEntries.size()));

        return new LeaderboardResponseDto(podium, topEntries, currentUserEntry, allEntries.size());
    }
}
