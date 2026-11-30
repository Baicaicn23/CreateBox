package com.createbox.vo;

import java.time.LocalDate;

/**
 * 项目时间线节点。
 * date 为空表示该节点尚未记录。
 */
public class TimelineNodeVO {

    private String label;
    private LocalDate date;

    public TimelineNodeVO() {
    }

    public TimelineNodeVO(String label, LocalDate date) {
        this.label = label;
        this.date = date;
    }

    public String getLabel() {
        return label;
    }

    public void setLabel(String label) {
        this.label = label;
    }

    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }

    public boolean isRecorded() {
        return date != null;
    }
}

