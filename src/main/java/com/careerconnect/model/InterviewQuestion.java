package com.careerconnect.model;

import java.io.Serializable;
import java.util.List;

public class InterviewQuestion implements Serializable {
    private static final long serialVersionUID = 1L;
    private String key;
    private String category; // JAVA, OOP, SQL, JDBC, SERVLETS, JSP, HTML, CSS, JAVASCRIPT, REACT, APTITUDE, HR
    private String difficulty; // EASY, MEDIUM, HARD
    private String question;
    private String answer;
    private String tip;
    private List<String> options;
    private int correctOptionIndex;
    private String explanation;
    private boolean completed;

    public InterviewQuestion() {}

    public InterviewQuestion(String key, String category, String difficulty, String question, String answer, String tip) {
        this.key = key;
        this.category = category;
        this.difficulty = difficulty;
        this.question = question;
        this.answer = answer;
        this.tip = tip;
    }

    public InterviewQuestion(String key, String category, String difficulty, String question, String answer, String tip, List<String> options, int correctOptionIndex) {
        this(key, category, difficulty, question, answer, tip);
        this.options = options;
        this.correctOptionIndex = correctOptionIndex;
        this.explanation = answer;
    }

    public String getKey() { return key; }
    public void setKey(String key) { this.key = key; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    public String getDifficulty() { return difficulty; }
    public void setDifficulty(String difficulty) { this.difficulty = difficulty; }
    public String getQuestion() { return question; }
    public void setQuestion(String question) { this.question = question; }
    public String getAnswer() { return answer; }
    public void setAnswer(String answer) { this.answer = answer; }
    public String getTip() { return tip; }
    public void setTip(String tip) { this.tip = tip; }
    public List<String> getOptions() { return options; }
    public void setOptions(List<String> options) { this.options = options; }
    public int getCorrectOptionIndex() { return correctOptionIndex; }
    public void setCorrectOptionIndex(int correctOptionIndex) { this.correctOptionIndex = correctOptionIndex; }
    public String getExplanation() { return explanation; }
    public void setExplanation(String explanation) { this.explanation = explanation; }
    public boolean isCompleted() { return completed; }
    public void setCompleted(boolean completed) { this.completed = completed; }
}
