package com.example.vocab.srs;

import com.example.vocab.user.User;
import com.example.vocab.words.Word;
import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;

@Entity
@Table(name = "review_item", uniqueConstraints = {
        @UniqueConstraint(columnNames = {"user_id", "word_id"})
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ReviewItem {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    private User user;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    private Word word;

    private int repetition; // SM-2 reps
    private double easiness = 2.5; // SM-2 EF
    private int intervalDays; // SM-2 interval in days

    private Instant lastReviewedAt;
    private Instant nextReviewAt;

    private int lapses; // count of failures

    @PrePersist
    void prePersist() {
        if (nextReviewAt == null) {
            nextReviewAt = Instant.now();
        }
    }
}
