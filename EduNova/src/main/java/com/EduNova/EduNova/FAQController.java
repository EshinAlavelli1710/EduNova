
package com.EduNova.EduNova;

import jakarta.servlet.http.HttpSession;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.ResponseEntity;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/faqs")
public class FAQController {

    private final FAQRepository faqRepository;

    public FAQController(FAQRepository faqRepository) {
        this.faqRepository = faqRepository;
    }

    private boolean isAdmin(HttpSession session) {
        return "ADMIN".equals(session.getAttribute("role"));
    }

    @GetMapping
    public List<FAQ> getFAQs() {
        return faqRepository.findByActiveTrue();
    }

    @PostMapping
    public ResponseEntity<?> addFAQ(
            @RequestBody FAQ faq, HttpSession session) {

        if (!isAdmin(session)) {
            return ResponseEntity.status(403)
                    .body(Map.of("message", "Admin access required"));
        }

        if (faq.getQuestion() == null ||
            faq.getQuestion().isBlank() ||
            faq.getAnswer() == null ||
            faq.getAnswer().isBlank()) {

            return ResponseEntity.badRequest()
                    .body(Map.of("message", "Question and answer are required"));
        }

        faq.setActive(true);

        return ResponseEntity.ok(faqRepository.save(faq));
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateFAQ(
            @PathVariable Long id,
            @RequestBody FAQ updated,
            HttpSession session) {

        if (!isAdmin(session)) {
            return ResponseEntity.status(403)
                    .body(Map.of("message", "Admin access required"));
        }

        if (updated.getQuestion() == null ||
            updated.getQuestion().isBlank() ||
            updated.getAnswer() == null ||
            updated.getAnswer().isBlank()) {
            return ResponseEntity.badRequest()
                    .body(Map.of("message", "Question and answer are required"));
        }

        return faqRepository.findById(id).map(faq -> {
            faq.setQuestion(updated.getQuestion());
            faq.setAnswer(updated.getAnswer());
            faq.setCategory(updated.getCategory());
            faq.setKeywords(updated.getKeywords());

            return ResponseEntity.ok(faqRepository.save(faq));
        }).orElseGet(() ->
            ResponseEntity.notFound().build()
        );
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteFAQ(
            @PathVariable Long id, HttpSession session) {

        if (!isAdmin(session)) {
            return ResponseEntity.status(403)
                    .body(Map.of("message", "Admin access required"));
        }

        if (!faqRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }

        faqRepository.deleteById(id);

        return ResponseEntity.ok(
            Map.of("message", "FAQ deleted successfully")
        );
    }
}
