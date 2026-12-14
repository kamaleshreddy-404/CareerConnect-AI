package com.careerconnect.model;

import java.io.Serializable;

public class InterviewQuestion implements Serializable {
    private static final long serialVersionUID = 1L;
    private String key;
    private String category; // JAVA, SQL, TECHNICAL, HR, APTITUDE
    private String difficulty; // EASY, MEDIUM, HARD
    private String question;
    private String answer;
    private String tip;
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
    public boolean isCompleted() { return completed; }
    public void setCompleted(boolean completed) { this.completed = completed; }
}
