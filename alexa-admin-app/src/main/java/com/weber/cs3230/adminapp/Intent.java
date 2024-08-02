package com.weber.cs3230.adminapp;

import java.util.ArrayList;
import java.util.List;

public class Intent {
    private String name;
    private String dateAdded;
    private List<String> answers;

    public Intent(String name, String dateAdded) {
        this.name = name;
        this.dateAdded = dateAdded;
        this.answers = new ArrayList<>();
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDateAdded() {
        return dateAdded;
    }

    public void setDateAdded(String dateAdded) {
        this.dateAdded = dateAdded;
    }

    public List<String> getAnswers() {
        return answers;
    }

    public void setAnswers(List<String> answers) {
        this.answers = answers;
    }

    public void addAnswer(String answer) {
        this.answers.add(answer);
    }

    public void removeAnswer(String answer) {
        this.answers.remove(answer);
    }
}
