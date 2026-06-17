package com.example.bean;

import java.io.Serializable;
import java.sql.Timestamp;

public class Reservation implements Serializable {
    private Integer id;
    private Integer readerId;
    private Integer bookId;
    private String status;
    private Timestamp requestTime;
    private Timestamp readyTime;
    private Timestamp completeTime;
    private String readerName;
    private String bookTitle;
    private String bookAuthor;

    public Reservation() {}

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public Integer getReaderId() { return readerId; }
    public void setReaderId(Integer readerId) { this.readerId = readerId; }
    public Integer getBookId() { return bookId; }
    public void setBookId(Integer bookId) { this.bookId = bookId; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public Timestamp getRequestTime() { return requestTime; }
    public void setRequestTime(Timestamp requestTime) { this.requestTime = requestTime; }
    public Timestamp getReadyTime() { return readyTime; }
    public void setReadyTime(Timestamp readyTime) { this.readyTime = readyTime; }
    public Timestamp getCompleteTime() { return completeTime; }
    public void setCompleteTime(Timestamp completeTime) { this.completeTime = completeTime; }
    public String getReaderName() { return readerName; }
    public void setReaderName(String readerName) { this.readerName = readerName; }
    public String getBookTitle() { return bookTitle; }
    public void setBookTitle(String bookTitle) { this.bookTitle = bookTitle; }
    public String getBookAuthor() { return bookAuthor; }
    public void setBookAuthor(String bookAuthor) { this.bookAuthor = bookAuthor; }
}
