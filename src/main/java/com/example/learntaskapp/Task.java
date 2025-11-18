package com.example.learntaskapp;

import java.io.Serializable;

public class Task implements Serializable {
    private String name;
    private String type;
    private boolean completed;
    private long completedTime;

    public Task(String name, String type) {
        this.name = name;
        this.type = type;
        this.completed = false;
        this.completedTime = 0;
    }

    public String getName() { return name; }
    public String getType() { return type; }
    public boolean isCompleted() { return completed; }
    public void setCompleted(boolean completed) { this.completed = completed; }
    public long getCompletedTime() { return completedTime; }
    public void setCompletedTime(long completedTime) { this.completedTime = completedTime; }
}