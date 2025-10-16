package com.example.vocab.words;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "word", indexes = {
        @Index(columnList = "lemma"),
        @Index(columnList = "language")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Word {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String lemma; // base form of the word

    @Column(nullable = false)
    private String language; // e.g., en, zh, es

    @Column(length = 2000)
    private String meaning; // primary meaning in user's base language

    @Column(length = 2000)
    private String synonyms;

    @Column(length = 4000)
    private String example;

    private String phonetic;
}
