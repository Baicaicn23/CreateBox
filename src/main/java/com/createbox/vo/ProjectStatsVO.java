package com.createbox.vo;

/**
 * 项目列表顶部统计指标。
 */
public class ProjectStatsVO {

    private final long totalProjects;
    private final long inProgressProjects;
    private final long awardedProjects;
    private final long totalMembers;

    public ProjectStatsVO(
            long totalProjects,
            long inProgressProjects,
            long awardedProjects,
            long totalMembers
    ) {
        this.totalProjects = totalProjects;
        this.inProgressProjects = inProgressProjects;
        this.awardedProjects = awardedProjects;
        this.totalMembers = totalMembers;
    }

    public long getTotalProjects() {
        return totalProjects;
    }

    public long getInProgressProjects() {
        return inProgressProjects;
    }

    public long getAwardedProjects() {
        return awardedProjects;
    }

    public long getTotalMembers() {
        return totalMembers;
    }
}

