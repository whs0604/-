package com.example.bean;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * 图书元数据增强类
 * 用于存储AI生成的内容增强信息
 */
public class BookMetadata implements Serializable {
    private static final long serialVersionUID = 1L;
    
    private Book book;
    private String summary;
    private List<String> keyPoints;
    private String targetAudience;
    private String readingTips;
    private List<String> tags;
    
    public BookMetadata() {
        this.keyPoints = new ArrayList<>();
        this.tags = new ArrayList<>();
    }
    
    public BookMetadata(Book book) {
        this();
        this.book = book;
    }
    
    public Book getBook() {
        return book;
    }
    
    public void setBook(Book book) {
        this.book = book;
    }
    
    public String getSummary() {
        return summary;
    }
    
    public void setSummary(String summary) {
        this.summary = summary;
    }
    
    public List<String> getKeyPoints() {
        return keyPoints;
    }
    
    public void setKeyPoints(List<String> keyPoints) {
        this.keyPoints = keyPoints != null ? keyPoints : new ArrayList<>();
    }
    
    public void addKeyPoint(String keyPoint) {
        if (this.keyPoints == null) {
            this.keyPoints = new ArrayList<>();
        }
        this.keyPoints.add(keyPoint);
    }
    
    public String getTargetAudience() {
        return targetAudience;
    }
    
    public void setTargetAudience(String targetAudience) {
        this.targetAudience = targetAudience;
    }
    
    public String getReadingTips() {
        return readingTips;
    }
    
    public void setReadingTips(String readingTips) {
        this.readingTips = readingTips;
    }
    
    public List<String> getTags() {
        return tags;
    }
    
    public void setTags(List<String> tags) {
        this.tags = tags != null ? tags : new ArrayList<>();
    }
    
    public void addTag(String tag) {
        if (this.tags == null) {
            this.tags = new ArrayList<>();
        }
        this.tags.add(tag);
    }
    
    @Override
    public String toString() {
        return "BookMetadata{" +
                "book=" + (book != null ? book.getTitle() : "null") +
                ", summary='" + summary + '\'' +
                ", keyPoints=" + keyPoints +
                ", targetAudience='" + targetAudience + '\'' +
                ", readingTips='" + readingTips + '\'' +
                ", tags=" + tags +
                '}';
    }
}
