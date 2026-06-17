package com.example.bean;

import java.io.Serializable;
import java.sql.Timestamp;

public class Admin implements Serializable {
    private Integer id;
    private String username;
    private String password;
    private String realName;
    private Timestamp createTime;

    public Admin() {
    }

    public Admin(Integer id, String username, String password, String realName, Timestamp createTime) {
        this.id = id;
        this.username = username;
        this.password = password;
        this.realName = realName;
        this.createTime = createTime;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getRealName() {
        return realName;
    }

    public void setRealName(String realName) {
        this.realName = realName;
    }

    public Timestamp getCreateTime() {
        return createTime;
    }

    public void setCreateTime(Timestamp createTime) {
        this.createTime = createTime;
    }
}
