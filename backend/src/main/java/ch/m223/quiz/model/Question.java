package ch.m223.quiz.model;

import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.Version;

import java.util.List;

import org.hibernate.annotations.ColumnDefault;

@Entity
@Table(name = "questions")
public class Question {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    private Category category;

    private String text;

    @ElementCollection(fetch = FetchType.EAGER)
    private List<String> answers;

    private String correct;

    @Version
    @ColumnDefault("0")
    private Long version;

    public Question() {
    }

    public Question(Category category, String text, List<String> answers, String correct) {
        this.category = category;
        this.text = text;
        this.answers = answers;
        this.correct = correct;
    }

    public Long getId() {
        return id;
    }

    public Category getCategory() {
        return category;
    }

    public String getText() {
        return text;
    }

    public List<String> getAnswers() {
        return answers;
    }

    public String getCorrect() {
        return correct;
    }

    public void setCategory(Category category) {
        this.category = category;
    }

    public void setText(String text) {
        this.text = text;
    }

    public void setAnswers(List<String> answers) {
        this.answers = answers;
    }

    public void setCorrect(String correct) {
        this.correct = correct;
    }

    public Long getVersion() {
        return version;
    }
}
