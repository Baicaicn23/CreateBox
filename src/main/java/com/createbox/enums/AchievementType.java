package com.createbox.enums;

/**
 * 成果标签枚举。
 */
public enum AchievementType {

    SOFTWARE_COPYRIGHT("软著"),
    PATENT("专利"),
    COMPETITION_AWARD("竞赛奖项"),
    PAPER("论文"),
    OPEN_SOURCE("开源项目");

    private final String label;

    AchievementType(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    public String getCode() {
        return name();
    }

    public static AchievementType fromCode(String code) {
        for (AchievementType type : values()) {
            if (type.name().equals(code)) {
                return type;
            }
        }
        return null;
    }
}

