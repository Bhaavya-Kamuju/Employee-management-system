package com.ems.dto;

import java.util.List;

public class EmailRequest {

    private String subject;
    private String message;

    // ➕ OPTIONAL (used only for selected users)
    private List<Long> userIds;

    public String getSubject() {
        return subject;
    }

    public void setSubject(String subject) {
        this.subject = subject;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public List<Long> getUserIds() {
        return userIds;
    }

    public void setUserIds(List<Long> userIds) {
        this.userIds = userIds;
    }
}
