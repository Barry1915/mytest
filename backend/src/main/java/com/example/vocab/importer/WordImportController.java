package com.example.vocab.importer;

import com.example.vocab.words.Word;
import com.example.vocab.words.WordRepository;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;
import org.springframework.http.MediaType;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

@RestController
@RequestMapping("/api/import")
public class WordImportController {
    private final WordRepository words;

    public WordImportController(WordRepository words) {
        this.words = words;
    }

    @PostMapping(path = "/csv", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Transactional
    public String importCsv(@RequestParam("file") MultipartFile file,
                            @RequestParam(defaultValue = "en") String language) throws IOException {
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(file.getInputStream(), StandardCharsets.UTF_8))) {
            CSVParser parser = CSVFormat.DEFAULT
                    .builder()
                    .setHeader("lemma", "meaning", "synonyms", "example", "phonetic")
                    .setSkipHeaderRecord(true)
                    .build()
                    .parse(reader);
            int count = 0;
            for (CSVRecord rec : parser) {
                Word w = Word.builder()
                        .lemma(rec.get("lemma"))
                        .language(language)
                        .meaning(rec.get("meaning"))
                        .synonyms(rec.get("synonyms"))
                        .example(rec.get("example"))
                        .phonetic(rec.get("phonetic"))
                        .build();
                words.save(w);
                count++;
            }
            return "Imported " + count + " words";
        }
    }
}
