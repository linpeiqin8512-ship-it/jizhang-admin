package com.example.jizhangadmin.dto;

public class DailyExpenseItem {
    private String date;
    private double total;

    public DailyExpenseItem() {
    }

    public DailyExpenseItem(String date, double total) {
        this.date = date;
        this.total = total;
    }

    public String getDate() { return date; }
    public void setDate(String date) { this.date = date; }
    public double getTotal() { return total; }
    public void setTotal(double total) { this.total = total; }
}
