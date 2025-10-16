package com.example.vocab.srs;

import com.example.vocab.user.User;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/review")
public class ReviewController {

    private final ReviewService reviewService;

    public ReviewController(ReviewService reviewService) {
        this.reviewService = reviewService;
    }

    @GetMapping("/queue")
    public Page<ReviewItem> queue(Authentication auth,
                                  @RequestParam(defaultValue = "0") int page,
                                  @RequestParam(defaultValue = "20") int size) {
        User user = reviewService.currentUser(auth);
        return reviewService.getDueQueue(user, page, Math.min(100, Math.max(1, size)));
    }

    public record GradeRequest(int quality) {}

    @PostMapping("/grade/{wordId}")
    public ResponseEntity<ReviewItem> grade(Authentication auth, @PathVariable Long wordId, @RequestBody GradeRequest req) {
        User user = reviewService.currentUser(auth);
        try {
            ReviewItem updated = reviewService.grade(user, wordId, req.quality());
            return ResponseEntity.ok(updated);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
    }
}
