package com.example.sprout.model;

/** ストリーク統計（週/月/年の消化タスク数・知識の実獲得数） */
public class StreakStats {

    private int weekTaskCount;
    private int weekKnowledgeCount;
    private int monthTaskCount;
    private int monthKnowledgeCount;
    private int yearTaskCount;
    private int yearKnowledgeCount;
    private int streakDays;

    public int getWeekTaskCount()        { return weekTaskCount; }
    public void setWeekTaskCount(int v)  { this.weekTaskCount = v; }

    public int getWeekKnowledgeCount()       { return weekKnowledgeCount; }
    public void setWeekKnowledgeCount(int v) { this.weekKnowledgeCount = v; }

    public int getMonthTaskCount()        { return monthTaskCount; }
    public void setMonthTaskCount(int v)  { this.monthTaskCount = v; }

    public int getMonthKnowledgeCount()       { return monthKnowledgeCount; }
    public void setMonthKnowledgeCount(int v) { this.monthKnowledgeCount = v; }

    public int getYearTaskCount()        { return yearTaskCount; }
    public void setYearTaskCount(int v)  { this.yearTaskCount = v; }

    public int getYearKnowledgeCount()       { return yearKnowledgeCount; }
    public void setYearKnowledgeCount(int v) { this.yearKnowledgeCount = v; }

    public int getStreakDays()       { return streakDays; }
    public void setStreakDays(int v) { this.streakDays = v; }
}
