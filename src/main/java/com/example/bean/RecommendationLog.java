package com.example.bean;

import java.io.Serializable;
import java.sql.Timestamp;

/**
 * 推荐记录实体类
 * 记录用户推荐点击和借阅行为
 */
public class RecommendationLog implements Serializable {
    private Integer id;
    private Integer readerId;
    private Integer bookId;
    private String recommendType;
    private Double score;
    private String reason;
    private Integer clickCount;
    private Integer logBorrowCount;
    private Timestamp createTime;
    private Timestamp updateTime;
    
    public RecommendationLog() {
        this.clickCount = 0;
        this.logBorrowCount = 0;
        this.score = 0.0;
    }
    
    public RecommendationLog(Integer readerId, Integer bookId, String recommendType, 
                            Double score, String reason) {
        this();
        this.readerId = readerId;
        this.bookId = bookId;
        this.recommendType = recommendType;
        this.score = score;
        this.reason = reason;
    }
    
    public Integer getId() {
        return id;
    }
    
    public void setId(Integer id) {
        this.id = id;
    }
    
    public Integer getReaderId() {
        return readerId;
    }
    
    public void setReaderId(Integer readerId) {
        this.readerId = readerId;
    }
    
    public Integer getBookId() {
        return bookId;
    }
    
    public void setBookId(Integer bookId) {
        this.bookId = bookId;
    }
    
    public String getRecommendType() {
        return recommendType;
    }
    
    public void setRecommendType(String recommendType) {
        this.recommendType = recommendType;
    }
    
    public Double getScore() {
        return score;
    }
    
    public void setScore(Double score) {
        this.score = score;
    }
    
    public String getReason() {
        return reason;
    }
    
    public void setReason(String reason) {
        this.reason = reason;
    }
    
    public Integer getClickCount() {
        return clickCount;
    }
    
    public void setClickCount(Integer clickCount) {
        this.clickCount = clickCount;
    }
    
    public Integer getLogBorrowCount() {
        return logBorrowCount;
    }
    
    public void setLogBorrowCount(Integer logBorrowCount) {
        this.logBorrowCount = logBorrowCount;
    }
    
    public Timestamp getCreateTime() {
        return createTime;
    }
    
    public void setCreateTime(Timestamp createTime) {
        this.createTime = createTime;
    }
    
    public Timestamp getUpdateTime() {
        return updateTime;
    }
    
    public void setUpdateTime(Timestamp updateTime) {
        this.updateTime = updateTime;
    }
    
    @Override
    public String toString() {
        return "RecommendationLog{" +
                "id=" + id +
                ", readerId=" + readerId +
                ", bookId=" + bookId +
                ", recommendType='" + recommendType + '\'' +
                ", score=" + score +
                ", reason='" + reason + '\'' +
                ", clickCount=" + clickCount +
                ", logBorrowCount=" + logBorrowCount +
                '}';
    }
}
