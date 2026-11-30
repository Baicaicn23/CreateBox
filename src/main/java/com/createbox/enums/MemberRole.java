package com.createbox.enums;

/**
 * 项目成员角色枚举。
 */
public enum MemberRole {

    LEADER("项目负责人"),
    CORE("核心成员"),
    MEMBER("普通成员");

    private final String label;

    MemberRole(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    public String getCode() {
        return name();
    }

    public static MemberRole fromCode(String code) {
        for (MemberRole role : values()) {
            if (role.name().equals(code)) {
                return role;
            }
        }
        return null;
    }
}

