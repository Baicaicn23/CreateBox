package com.createbox.vo;

import java.time.LocalDate;
import java.util.List;

/**
 * 项目详情页展示对象，组合项目、成员、成果和时间线数据。
 */
public class ProjectDetailVO {

    private Long id;
    private String name;
    private String track;
    private String teamName;
    private String statusCode;
    private String statusLabel;
    private LocalDate startDate;
    private LocalDate midtermDate;
    private LocalDate finishDate;
    private LocalDate awardDate;
    private String description;
    // 关联数据在 Service 中组合，模板只负责展示。
    private List<ProjectMemberVO> members;
    private List<String> achievementLabels;
    private List<TimelineNodeVO> timeline;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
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

    public String getStatusCode() {
        return statusCode;
    }

    public void setStatusCode(String statusCode) {
        this.statusCode = statusCode;
    }

    public String getStatusLabel() {
        return statusLabel;
    }

    public void setStatusLabel(String statusLabel) {
        this.statusLabel = statusLabel;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
    }

    public LocalDate getMidtermDate() {
        return midtermDate;
    }

    public void setMidtermDate(LocalDate midtermDate) {
        this.midtermDate = midtermDate;
    }

    public LocalDate getFinishDate() {
        return finishDate;
    }

    public void setFinishDate(LocalDate finishDate) {
        this.finishDate = finishDate;
    }

    public LocalDate getAwardDate() {
        return awardDate;
    }

    public void setAwardDate(LocalDate awardDate) {
        this.awardDate = awardDate;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public List<ProjectMemberVO> getMembers() {
        return members;
    }

    public void setMembers(List<ProjectMemberVO> members) {
        this.members = members;
    }

    public List<String> getAchievementLabels() {
        return achievementLabels;
    }

    public void setAchievementLabels(List<String> achievementLabels) {
        this.achievementLabels = achievementLabels;
    }

    public List<TimelineNodeVO> getTimeline() {
        return timeline;
    }

    public void setTimeline(List<TimelineNodeVO> timeline) {
        this.timeline = timeline;
    }
}

