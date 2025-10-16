package com.example.vocab.words;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface WordRepository extends JpaRepository<Word, Long> {
    Page<Word> findByLanguageAndLemmaContainingIgnoreCase(String language, String lemma, Pageable pageable);
}
