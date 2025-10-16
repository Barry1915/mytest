package com.example.vocab.srs;

import com.example.vocab.user.User;
import com.example.vocab.words.Word;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ReviewLogRepository extends JpaRepository<ReviewLog, Long> {
    Page<ReviewLog> findByUserOrderByReviewedAtDesc(User user, Pageable pageable);
    Page<ReviewLog> findByUserAndWordOrderByReviewedAtDesc(User user, Word word, Pageable pageable);
}
