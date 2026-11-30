package com.createbox.enums;

/**
 * 项目状态枚举。
 * 数据库保存 name() 代码，页面显示中文 label。
 */
public enum ProjectStatus {

    PENDING("待立项"),
    IN_PROGRESS("进行中"),
    COMPLETED("已结题"),
    AWARDED("已获奖");

    private final String label;

    ProjectStatus(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    public String getCode() {
        return name();
    }

    public static ProjectStatus fromCode(String code) {
        for (ProjectStatus status : values()) {
            if (status.name().equals(code)) {
                return status;
            }
        }
        return null;
    }
}

