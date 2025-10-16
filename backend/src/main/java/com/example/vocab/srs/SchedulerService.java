package com.example.vocab.srs;

import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

@Service
public class SchedulerService {

    public record Sm2Result(double easiness, int intervalDays, int repetition) {}

    // Implements SM-2 with minor refinements and floor/ceil guards
    public Sm2Result scheduleSm2(double currentEasiness, int currentIntervalDays, int currentRepetition, int quality) {
        // quality: 0-5
        double newEasiness = currentEasiness + (0.1 - (5 - quality) * (0.08 + (5 - quality) * 0.02));
        if (newEasiness < 1.3) newEasiness = 1.3;

        int newRepetition = quality < 3 ? 0 : currentRepetition + 1;
        int newInterval;
        if (quality < 3) {
            newInterval = 1; // immediate review tomorrow
        } else {
            if (newRepetition == 1) newInterval = 1;
            else if (newRepetition == 2) newInterval = 6;
            else newInterval = (int) Math.round(currentIntervalDays * newEasiness);
            if (newInterval < 1) newInterval = 1;
        }
        return new Sm2Result(newEasiness, newInterval, newRepetition);
    }

    public Instant computeNextReview(Instant from, int days) {
        return from.plus(days, ChronoUnit.DAYS);
    }

    // Simple Ebbinghaus decay utility (optional for difficulty estimation)
    public double recallProbability(double hoursSinceReview, double memoryStrength) {
        // P(t) = exp(-t / s), s ~ memoryStrength (bigger => slower decay)
        double s = Math.max(1.0, memoryStrength);
        return Math.exp(-hoursSinceReview / s);
    }
}
