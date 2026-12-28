package com.grade.entity;

/**
 * 专业实体，对应 major 表。
 */
public class Major {

    public Long id;
    public String majorCode;
    public String majorName;
    public String college;
    public String description;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getMajorCode() { return majorCode; }
    public void setMajorCode(String majorCode) { this.majorCode = majorCode; }
    public String getMajorName() { return majorName; }
    public void setMajorName(String majorName) { this.majorName = majorName; }
    public String getCollege() { return college; }
    public void setCollege(String college) { this.college = college; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
}
