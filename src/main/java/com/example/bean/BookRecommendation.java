package com.example.bean;

import java.io.Serializable;

/**
 * 图书推荐结果包装类
 * 包含推荐理由和匹配度评分
 */
public class BookRecommendation implements Serializable {
    private static final long serialVersionUID = 1L;
    
    private Book book;
    private String reason;
    private Double score;
    private String recommendType;
    
    public BookRecommendation() {
    }
    
    public BookRecommendation(Book book) {
        this.book = book;
        this.score = 0.0;
        this.reason = "";
    }
    
    public BookRecommendation(Book book, String reason, Double score) {
        this.book = book;
        this.reason = reason;
        this.score = score;
    }
    
    public BookRecommendation(Book book, String reason, Double score, String recommendType) {
        this.book = book;
        this.reason = reason;
        this.score = score;
        this.recommendType = recommendType;
    }
    
    public Book getBook() {
        return book;
    }
    
    public void setBook(Book book) {
        this.book = book;
    }
    
    public String getReason() {
        return reason;
    }
    
    public void setReason(String reason) {
        this.reason = reason;
    }
    
    public Double getScore() {
        return score;
    }
    
    public void setScore(Double score) {
        this.score = score;
    }
    
    public String getRecommendType() {
        return recommendType;
    }
    
    public void setRecommendType(String recommendType) {
        this.recommendType = recommendType;
    }
    
    @Override
    public String toString() {
        return "BookRecommendation{" +
                "book=" + (book != null ? book.getTitle() : "null") +
                ", reason='" + reason + '\'' +
                ", score=" + score +
                ", recommendType='" + recommendType + '\'' +
                '}';
    }
}
