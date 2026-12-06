package com.JeHaIrLu.Etiqa_eMoney_System.domain;

import java.time.LocalDateTime;

/** One line in a fraud case timeline. */
public class CaseEvent {
    private final LocalDateTime time;
    private final String description;

    public CaseEvent(LocalDateTime time, String description) {
        this.time = time;
        this.description = description;
    }

    public LocalDateTime getTime() { return time; }
    public String getDescription() { return description; }
}
