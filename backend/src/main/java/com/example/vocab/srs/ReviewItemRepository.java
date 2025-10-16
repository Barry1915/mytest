package com.example.vocab.srs;

import com.example.vocab.user.User;
import com.example.vocab.words.Word;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.Instant;
import java.util.Optional;

public interface ReviewItemRepository extends JpaRepository<ReviewItem, Long> {
    Optional<ReviewItem> findByUserAndWord(User user, Word word);

    @EntityGraph(attributePaths = {"word"})
    Page<ReviewItem> findByUserAndNextReviewAtBeforeOrderByNextReviewAtAsc(User user, Instant before, Pageable pageable);
}
