package com.example.jizhangadmin.entity;

/**
 * 对应 Android 端 Record：
 * record_id, user_id, amount, type_name, category, remark, record_date
 */
public class Record {
    private Integer id;
    private Integer userId;
    private Double amount;
    private String typeName;
    private String category;
    private String remark;
    private String date;

    public Record() {
    }

    public Record(Integer id, Integer userId, Double amount, String typeName, String category, String remark, String date) {
        this.id = id;
        this.userId = userId;
        this.amount = amount;
        this.typeName = typeName;
        this.category = category;
        this.remark = remark;
        this.date = date;
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public Integer getUserId() { return userId; }
    public void setUserId(Integer userId) { this.userId = userId; }
    public Double getAmount() { return amount; }
    public void setAmount(Double amount) { this.amount = amount; }
    public String getTypeName() { return typeName; }
    public void setTypeName(String typeName) { this.typeName = typeName; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    public String getRemark() { return remark; }
    public void setRemark(String remark) { this.remark = remark; }
    public String getDate() { return date; }
    public void setDate(String date) { this.date = date; }
}

