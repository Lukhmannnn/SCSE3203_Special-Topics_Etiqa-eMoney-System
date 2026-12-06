package com.JeHaIrLu.Etiqa_eMoney_System.domain;

import java.time.LocalDateTime;

/** Read-only audit trail entry (who did what, when, from where, and the result). */
public class AuditEntry {
    private final LocalDateTime time;
    private final String user;
    private final String category;
    private final String detail;
    private final String source;
    private final boolean success;

    public AuditEntry(LocalDateTime time, String user, String category, String detail, String source, boolean success) {
        this.time = time;
        this.user = user;
        this.category = category;
        this.detail = detail;
        this.source = source;
        this.success = success;
    }

    public LocalDateTime getTime() { return time; }
    public String getUser() { return user; }
    public String getCategory() { return category; }
    public String getDetail() { return detail; }
    public String getSource() { return source; }
    public boolean isSuccess() { return success; }
}
