package com.example.jizhangadmin.dto;

public class RecordStats {
    private double totalExpense;
    private double totalIncome;
    private long todayCount;

    public RecordStats() {
    }

    public RecordStats(double totalExpense, double totalIncome, long todayCount) {
        this.totalExpense = totalExpense;
        this.totalIncome = totalIncome;
        this.todayCount = todayCount;
    }

    public double getTotalExpense() { return totalExpense; }
    public void setTotalExpense(double totalExpense) { this.totalExpense = totalExpense; }
    public double getTotalIncome() { return totalIncome; }
    public void setTotalIncome(double totalIncome) { this.totalIncome = totalIncome; }
    public long getTodayCount() { return todayCount; }
    public void setTodayCount(long todayCount) { this.todayCount = todayCount; }
}

