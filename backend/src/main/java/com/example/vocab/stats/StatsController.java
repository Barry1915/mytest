package com.example.vocab.stats;

import com.example.vocab.srs.ReviewLog;
import com.example.vocab.srs.ReviewLogRepository;
import com.example.vocab.user.User;
import com.example.vocab.user.UserRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/stats")
public class StatsController {
    private final ReviewLogRepository logs;
    private final UserRepository users;

    public StatsController(ReviewLogRepository logs, UserRepository users) {
        this.logs = logs;
        this.users = users;
    }

    private User current(String email) { return users.findByEmail(email).orElseThrow(); }

    public record RecentLogDto(long wordId, String lemma, int quality, String reviewedAt) {}

    @GetMapping("/recent")
    public List<RecentLogDto> recent(Authentication auth) {
        User u = current(auth.getName());
        return logs.findByUserOrderByReviewedAtDesc(u, PageRequest.of(0, 50))
                .getContent().stream()
                .map(this::toRecentDto)
                .toList();
    }

    @GetMapping("/daily")
    public Map<String, Long> daily(Authentication auth,
                                   @RequestParam(defaultValue = "7") int days) {
        User u = current(auth.getName());
        Instant now = Instant.now();
        Map<String, Long> result = new LinkedHashMap<>();
        for (int i = days - 1; i >= 0; i--) {
            LocalDate d = LocalDate.ofInstant(now.minusSeconds(86400L * i), ZoneOffset.UTC);
            result.put(d.toString(), 0L);
        }
        var page = logs.findByUserOrderByReviewedAtDesc(u, PageRequest.of(0, 1000));
        page.getContent().forEach(l -> {
            LocalDate d = LocalDate.ofInstant(l.getReviewedAt(), ZoneOffset.UTC);
            result.computeIfPresent(d.toString(), (k, v) -> v + 1);
        });
        return result;
    }

    private RecentLogDto toRecentDto(ReviewLog log) {
        return new RecentLogDto(
                log.getWord().getId(),
                log.getWord().getLemma(),
                log.getQuality(),
                log.getReviewedAt().toString()
        );
    }
}
