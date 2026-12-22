
package com.EduNova.EduNova;

import org.springframework.web.bind.annotation.*;
import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/chatbot")
public class ChatbotController {

    private final FAQRepository faqRepository;

    public ChatbotController(FAQRepository faqRepository) {
        this.faqRepository = faqRepository;
    }

    private static final Map<String, List<String>> SYNONYMS = Map.ofEntries(
        Map.entry("marks", List.of("result", "results", "grade", "score")),
        Map.entry("result", List.of("results", "marks", "grade", "score")),
        Map.entry("exam", List.of("examination", "test", "semester")),
        Map.entry("fee", List.of("fees", "payment", "tuition")),
        Map.entry("pay", List.of("payment", "fees")),
        Map.entry("book", List.of("library", "borrow", "issue")),
        Map.entry("job", List.of("placement", "career", "recruitment")),
        Map.entry("holiday", List.of("vacation", "closed")),
        Map.entry("certificate", List.of("study certificate", "tc")),
        Map.entry("present", List.of("attendance"))
    );

    private static final Set<String> STOP_WORDS = Set.of(
        "how", "what", "where", "when", "can", "could",
        "i", "my", "me", "the", "is", "are", "do",
        "does", "to", "for", "a", "an", "of", "in",
        "on", "please", "tell", "show", "give"
    );

    private String normalize(String text) {
        return text.toLowerCase()
                   .replaceAll("[^a-z0-9 ]", " ")
                   .replaceAll("\\s+", " ")
                   .trim();
    }

    private Set<String> getWords(String text) {
        Set<String> words = new HashSet<>();

        for (String word : normalize(text).split(" ")) {
            if (word.length() > 1 && !STOP_WORDS.contains(word)) {
                words.add(word);

                if (SYNONYMS.containsKey(word)) {
                    words.addAll(SYNONYMS.get(word));
                }
            }
        }

        return words;
    }

    @PostMapping("/ask")
    public Map<String, Object> askQuestion(
            @RequestBody Map<String, String> request) {

        String message = request.get("message");

        if (message == null || message.trim().isEmpty()) {
            return Map.of(
                "answer", "Please type a question so I can help you.",
                "matched", false
            );
        }

        Set<String> userWords = getWords(message);

        List<FAQ> faqs = faqRepository.findByActiveTrue();

        FAQ bestFAQ = null;
        int highestScore = 0;

        for (FAQ faq : faqs) {

            Set<String> questionWords =
                getWords(faq.getQuestion());

            Set<String> keywordWords =
                getWords(faq.getKeywords() == null
                    ? ""
                    : faq.getKeywords());

            int score = 0;

            for (String word : userWords) {
                if (questionWords.contains(word)) {
                    score += 3;
                }

                if (keywordWords.contains(word)) {
                    score += 2;
                }
            }

            if (score > highestScore) {
                highestScore = score;
                bestFAQ = faq;
            }
        }

        if (bestFAQ != null && highestScore >= 2) {
            return Map.of(
                "answer", bestFAQ.getAnswer(),
                "matched", true,
                "question", bestFAQ.getQuestion(),
                "category", bestFAQ.getCategory()
            );
        }

        return Map.of(
            "answer",
            "Sorry, I could not find an exact answer. " +
            "Please try asking in a different way or contact " +
            "your college administration office.",
            "matched", false
        );
    }
}
