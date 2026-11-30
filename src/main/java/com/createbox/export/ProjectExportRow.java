package com.createbox.export;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;

/**
 * Excel 导出行，字段顺序就是表格列顺序。
 */
public class ProjectExportRow {

    @ExcelProperty("序号")
    @ColumnWidth(8)
    private Integer index;

    @ExcelProperty("项目名称")
    @ColumnWidth(24)
    private String name;

    @ExcelProperty("赛道")
    @ColumnWidth(16)
    private String track;

    @ExcelProperty("团队")
    @ColumnWidth(20)
    private String teamName;

    @ExcelProperty("状态")
    @ColumnWidth(12)
    private String statusLabel;

    @ExcelProperty("立项日期")
    @ColumnWidth(14)
    private String startDate;

    @ExcelProperty("结题日期")
    @ColumnWidth(14)
    private String finishDate;

    @ExcelProperty("负责人")
    @ColumnWidth(14)
    private String leaderName;

    @ExcelProperty("成员人数")
    @ColumnWidth(10)
    private Integer memberCount;

    @ExcelProperty("成果标签")
    @ColumnWidth(28)
    private String achievementLabels;

    @ExcelProperty("更新时间")
    @ColumnWidth(20)
    private String updatedAt;

    public Integer getIndex() {
        return index;
    }

    public void setIndex(Integer index) {
        this.index = index;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getTrack() {
        return track;
    }

    public void setTrack(String track) {
        this.track = track;
    }

    public String getTeamName() {
        return teamName;
    }

    public void setTeamName(String teamName) {
        this.teamName = teamName;
    }

    public String getStatusLabel() {
        return statusLabel;
    }

    public void setStatusLabel(String statusLabel) {
        this.statusLabel = statusLabel;
    }

    public String getStartDate() {
        return startDate;
    }

    public void setStartDate(String startDate) {
        this.startDate = startDate;
    }

    public String getFinishDate() {
        return finishDate;
    }

    public void setFinishDate(String finishDate) {
        this.finishDate = finishDate;
    }

    public String getLeaderName() {
        return leaderName;
    }

    public void setLeaderName(String leaderName) {
        this.leaderName = leaderName;
    }

    public Integer getMemberCount() {
        return memberCount;
    }

    public void setMemberCount(Integer memberCount) {
        this.memberCount = memberCount;
    }

    public String getAchievementLabels() {
        return achievementLabels;
    }

    public void setAchievementLabels(String achievementLabels) {
        this.achievementLabels = achievementLabels;
    }

    public String getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(String updatedAt) {
        this.updatedAt = updatedAt;
    }
}

