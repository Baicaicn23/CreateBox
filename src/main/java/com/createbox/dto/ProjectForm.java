package com.createbox.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * 新增/编辑项目表单。
 * 它只负责接收页面输入，不直接作为数据库实体使用。
 */
public class ProjectForm {

    private Long id;

    // 项目基本信息
    @NotBlank(message = "项目名称不能为空")
    @Size(max = 100, message = "项目名称不能超过 100 个字符")
    private String name;

    @NotBlank(message = "赛道不能为空")
    @Size(max = 50, message = "赛道不能超过 50 个字符")
    private String track;

    @NotBlank(message = "团队名称不能为空")
    @Size(max = 100, message = "团队名称不能超过 100 个字符")
    private String teamName;

    @NotBlank(message = "请选择项目状态")
    private String status;

    // 项目关键时间节点
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate startDate;

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate midtermDate;

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate finishDate;

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate awardDate;

    // 项目简介
    @Size(max = 2000, message = "项目简介不能超过 2000 个字符")
    private String description;

    // 成员和成果是项目的关联数据，表单中一起提交，由 Service 事务保存。
    @Valid
    @Size(min = 1, message = "至少填写一名项目成员")
    private List<ProjectMemberForm> members = new ArrayList<>(List.of(new ProjectMemberForm()));

    private List<String> achievementTypes = new ArrayList<>();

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

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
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

    public List<ProjectMemberForm> getMembers() {
        return members;
    }

    public void setMembers(List<ProjectMemberForm> members) {
        this.members = members;
    }

    public List<String> getAchievementTypes() {
        return achievementTypes;
    }

    public void setAchievementTypes(List<String> achievementTypes) {
        this.achievementTypes = achievementTypes;
    }
}

