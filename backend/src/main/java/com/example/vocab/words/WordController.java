package com.example.vocab.words;

import com.example.vocab.srs.ReviewService;
import com.example.vocab.user.User;
import jakarta.validation.constraints.NotBlank;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/words")
public class WordController {
    private final WordRepository words;
    private final ReviewService reviewService;

    public WordController(WordRepository words, ReviewService reviewService) {
        this.words = words;
        this.reviewService = reviewService;
    }

    @GetMapping
    public Page<Word> search(@RequestParam(defaultValue = "en") String language,
                             @RequestParam(defaultValue = "") String q,
                             @RequestParam(defaultValue = "0") int page,
                             @RequestParam(defaultValue = "20") int size) {
        if (q.isBlank()) {
            return words.findAll(PageRequest.of(page, size));
        }
        return words.findByLanguageAndLemmaContainingIgnoreCase(language, q, PageRequest.of(page, size));
    }

    @PostMapping("/queue/{wordId}")
    public Word addToQueue(Authentication auth, @PathVariable Long wordId) {
        User user = reviewService.currentUser(auth);
        reviewService.addToQueue(user, wordId);
        return words.findById(wordId).orElseThrow();
    }

    @GetMapping("/suggest")
    public List<Word> suggest(@RequestParam(defaultValue = "en") String language,
                              @RequestParam(defaultValue = "20") int limit) {
        return reviewService.suggestNewWords(language, Math.min(100, Math.max(1, limit)));
    }
}
