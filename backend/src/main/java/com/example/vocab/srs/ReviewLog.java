package com.example.vocab.srs;

import com.example.vocab.user.User;
import com.example.vocab.words.Word;
import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;

@Entity
@Table(name = "review_log", indexes = {
        @Index(columnList = "user_id"),
        @Index(columnList = "word_id"),
        @Index(columnList = "reviewedAt")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ReviewLog {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    private User user;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    private Word word;

    private int quality; // 0-5 score
    private double easinessAfter;
    private int intervalAfter;
    private int repetitionAfter;

    private Instant reviewedAt;

    @PrePersist
    void prePersist() {
        if (reviewedAt == null) reviewedAt = Instant.now();
    }
}
