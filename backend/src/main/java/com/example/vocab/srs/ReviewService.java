package com.example.vocab.srs;

import com.example.vocab.user.User;
import com.example.vocab.user.UserRepository;
import com.example.vocab.words.Word;
import com.example.vocab.words.WordRepository;
import jakarta.transaction.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

@Service
public class ReviewService {
    private final WordRepository words;
    private final ReviewItemRepository reviewItems;
    private final ReviewLogRepository reviewLogs;
    private final SchedulerService schedulerService;
    private final UserRepository users;

    public ReviewService(WordRepository words, ReviewItemRepository reviewItems, ReviewLogRepository reviewLogs, SchedulerService schedulerService, UserRepository users) {
        this.words = words;
        this.reviewItems = reviewItems;
        this.reviewLogs = reviewLogs;
        this.schedulerService = schedulerService;
        this.users = users;
    }

    public User currentUser(Authentication authentication) {
        String email = authentication.getName();
        return users.findByEmail(email).orElseThrow();
    }

    public Page<ReviewItem> getDueQueue(User user, int page, int size) {
        return reviewItems.findByUserAndNextReviewAtBeforeOrderByNextReviewAtAsc(user, Instant.now(), PageRequest.of(page, size));
    }

    @Transactional
    public ReviewItem addToQueue(User user, Long wordId) {
        Word word = words.findById(wordId).orElseThrow();
        Optional<ReviewItem> existing = reviewItems.findByUserAndWord(user, word);
        if (existing.isPresent()) return existing.get();
        ReviewItem item = ReviewItem.builder()
                .user(user)
                .word(word)
                .repetition(0)
                .easiness(2.5)
                .intervalDays(0)
                .nextReviewAt(Instant.now())
                .build();
        return reviewItems.save(item);
    }

    @Transactional
    public ReviewItem grade(User user, Long wordId, int quality) {
        if (quality < 0 || quality > 5) throw new IllegalArgumentException("quality must be 0..5");
        Word word = words.findById(wordId).orElseThrow();
        ReviewItem item = reviewItems.findByUserAndWord(user, word).orElseThrow();

        var result = schedulerService.scheduleSm2(item.getEasiness(), item.getIntervalDays(), item.getRepetition(), quality);
        item.setEasiness(result.easiness());
        item.setIntervalDays(result.intervalDays());
        item.setRepetition(result.repetition());
        item.setLastReviewedAt(Instant.now());
        item.setNextReviewAt(schedulerService.computeNextReview(item.getLastReviewedAt(), item.getIntervalDays()));
        if (quality < 3) {
            item.setLapses(item.getLapses() + 1);
        }

        ReviewLog log = ReviewLog.builder()
                .user(user)
                .word(word)
                .quality(quality)
                .easinessAfter(item.getEasiness())
                .intervalAfter(item.getIntervalDays())
                .repetitionAfter(item.getRepetition())
                .reviewedAt(item.getLastReviewedAt())
                .build();
        reviewLogs.save(log);

        return reviewItems.save(item);
    }

    public List<Word> suggestNewWords(String language, int limit) {
        return words.findAll(PageRequest.of(0, limit)).getContent();
    }
}
