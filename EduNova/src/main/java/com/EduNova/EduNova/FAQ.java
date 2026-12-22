
package com.EduNova.EduNova;

import jakarta.persistence.*;

@Entity
@Table(name = "faqs")
public class FAQ {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 500)
    private String question;

    @Column(nullable = false, length = 2000)
    private String answer;

    private String category;

    private String keywords;

    private boolean active = true;

    public FAQ() {}

    public FAQ(String question, String answer,
               String category, String keywords) {
        this.question = question;
        this.answer = answer;
        this.category = category;
        this.keywords = keywords;
        this.active = true;
    }

    public Long getId() { return id; }

    public String getQuestion() { return question; }
    public void setQuestion(String question) {
        this.question = question;
    }

    public String getAnswer() { return answer; }
    public void setAnswer(String answer) {
        this.answer = answer;
    }

    public String getCategory() { return category; }
    public void setCategory(String category) {
        this.category = category;
    }

    public String getKeywords() { return keywords; }
    public void setKeywords(String keywords) {
        this.keywords = keywords;
    }

    public boolean isActive() { return active; }
    public void setActive(boolean active) {
        this.active = active;
    }
}
