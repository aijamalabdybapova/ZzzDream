package com.example.zzzdream;

import java.util.Date;

public class SleepRecord {
    private String id;
    private String userId;
    private Date sleepTime;
    private Date wakeTime;
    private double duration;
    private double quality;
    private int interruptions;
    private String notes;
    private Date createdAt;

    // Конструкторы
    public SleepRecord() {}

    // Геттеры и сеттеры
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }

    public Date getSleepTime() { return sleepTime; }
    public void setSleepTime(Date sleepTime) { this.sleepTime = sleepTime; }

    public Date getWakeTime() { return wakeTime; }
    public void setWakeTime(Date wakeTime) { this.wakeTime = wakeTime; }

    public double getDuration() { return duration; }
    public void setDuration(double duration) { this.duration = duration; }

    public double getQuality() { return quality; }
    public void setQuality(double quality) { this.quality = quality; }

    public int getInterruptions() { return interruptions; }
    public void setInterruptions(int interruptions) { this.interruptions = interruptions; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }

    public Date getCreatedAt() { return createdAt; }
    public void setCreatedAt(Date createdAt) { this.createdAt = createdAt; }
}