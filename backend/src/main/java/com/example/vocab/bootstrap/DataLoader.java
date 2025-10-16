package com.example.vocab.bootstrap;

import com.example.vocab.words.Word;
import com.example.vocab.words.WordRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.stream.Collectors;

@Component
public class DataLoader implements CommandLineRunner {
    private final WordRepository words;

    public DataLoader(WordRepository words) {
        this.words = words;
    }

    @Override
    public void run(String... args) throws Exception {
        if (words.count() > 0) return;
        var res = new ClassPathResource("data/seed_en_basic.csv");
        if (!res.exists()) return;
        try (var reader = new BufferedReader(new InputStreamReader(res.getInputStream(), StandardCharsets.UTF_8))) {
            String header = reader.readLine();
            String line;
            while ((line = reader.readLine()) != null) {
                String[] cols = line.split(",", -1);
                if (cols.length < 5) continue;
                Word w = Word.builder()
                        .lemma(cols[0])
                        .language("en")
                        .meaning(cols[1])
                        .synonyms(cols[2])
                        .example(cols[3])
                        .phonetic(cols[4])
                        .build();
                words.save(w);
            }
        }
    }
}
