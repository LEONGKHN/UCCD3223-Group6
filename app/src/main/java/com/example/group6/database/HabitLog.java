package com.example.group6.database;

public class HabitLog {
    private int id;
    private String activityType;
    private String logDate;
    private String logTime;

    public HabitLog() {}

    public HabitLog(int id, String activityType, String logDate, String logTime) {
        this.id = id;
        this.activityType = activityType;
        this.logDate = logDate;
        this.logTime = logTime;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getActivityType() { return activityType; }
    public void setActivityType(String activityType) { this.activityType = activityType; }

    public String getLogDate() { return logDate; }
    public void setLogDate(String logDate) { this.logDate = logDate; }

    public String getLogTime() { return logTime; }
    public void setLogTime(String logTime) { this.logTime = logTime; }
}
