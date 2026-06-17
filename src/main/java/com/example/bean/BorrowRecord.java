package com.example.bean;

import java.io.Serializable;
import java.sql.Timestamp;

public class BorrowRecord implements Serializable {
    private Integer id;
    private Integer readerId;
    private Integer bookId;
    private Integer adminId;
    private Timestamp borrowTime;
    private Timestamp returnTime;
    private String status;

    private String readerName;
    private String readerNo;
    private String bookTitle;
    private String adminName;

    private Timestamp expectedReturnTime;
    private Integer renewCount;

    public BorrowRecord() {
    }

    public BorrowRecord(Integer id, Integer readerId, Integer bookId, Integer adminId, 
                        Timestamp borrowTime, Timestamp returnTime, String status) {
        this.id = id;
        this.readerId = readerId;
        this.bookId = bookId;
        this.adminId = adminId;
        this.borrowTime = borrowTime;
        this.returnTime = returnTime;
        this.status = status;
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

    public Integer getAdminId() {
        return adminId;
    }

    public void setAdminId(Integer adminId) {
        this.adminId = adminId;
    }

    public Timestamp getBorrowTime() {
        return borrowTime;
    }

    public void setBorrowTime(Timestamp borrowTime) {
        this.borrowTime = borrowTime;
    }

    public Timestamp getReturnTime() {
        return returnTime;
    }

    public void setReturnTime(Timestamp returnTime) {
        this.returnTime = returnTime;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getReaderName() {
        return readerName;
    }

    public void setReaderName(String readerName) {
        this.readerName = readerName;
    }

    public String getReaderNo() {
        return readerNo;
    }

    public void setReaderNo(String readerNo) {
        this.readerNo = readerNo;
    }

    public String getBookTitle() {
        return bookTitle;
    }

    public void setBookTitle(String bookTitle) {
        this.bookTitle = bookTitle;
    }

    public String getAdminName() {
        return adminName;
    }

    public void setAdminName(String adminName) {
        this.adminName = adminName;
    }

    public Timestamp getExpectedReturnTime() {
        return expectedReturnTime;
    }

    public void setExpectedReturnTime(Timestamp expectedReturnTime) {
        this.expectedReturnTime = expectedReturnTime;
    }

    public Integer getRenewCount() {
        return renewCount;
    }

    public void setRenewCount(Integer renewCount) {
        this.renewCount = renewCount;
    }
}
