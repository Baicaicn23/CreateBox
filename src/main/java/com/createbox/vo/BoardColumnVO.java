package com.createbox.vo;

import java.util.List;

/**
 * 看板中的一列，例如“进行中”及其项目卡片。
 */
public class BoardColumnVO {

    private final String statusCode;
    private final String statusLabel;
    private final long total;
    private final List<ProjectListItemVO> projects;

    public BoardColumnVO(
            String statusCode,
            String statusLabel,
            long total,
            List<ProjectListItemVO> projects
    ) {
        this.statusCode = statusCode;
        this.statusLabel = statusLabel;
        this.total = total;
        this.projects = projects;
    }

    public String getStatusCode() {
        return statusCode;
    }

    public String getStatusLabel() {
        return statusLabel;
    }

    public long getTotal() {
        return total;
    }

    public List<ProjectListItemVO> getProjects() {
        return projects;
    }
}

