package com.createbox.service;

import com.createbox.dto.ProjectForm;
import com.createbox.dto.ProjectMemberForm;
import com.createbox.entity.Project;
import com.createbox.exception.BusinessException;
import com.createbox.exception.ProjectNotFoundException;
import com.createbox.mapper.ProjectAchievementMapper;
import com.createbox.mapper.ProjectMapper;
import com.createbox.mapper.ProjectMemberMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * 项目业务规则测试：日期校验、状态要求和项目不存在场景。
 */
@ExtendWith(MockitoExtension.class)
class ProjectServiceTest {

    @Mock
    private ProjectMapper projectMapper;

    @Mock
    private ProjectMemberMapper projectMemberMapper;

    @Mock
    private ProjectAchievementMapper projectAchievementMapper;

    @InjectMocks
    private ProjectService projectService;

    @Test
    void createRejectsFinishDateBeforeStartDate() {
        ProjectForm form = baseForm("COMPLETED");
        form.setStartDate(LocalDate.of(2026, 5, 1));
        form.setFinishDate(LocalDate.of(2026, 1, 1));

        assertThatThrownBy(() -> projectService.createProject(form))
                .isInstanceOf(BusinessException.class)
                .hasMessage("结题日期不能早于立项日期");
    }

    @Test
    void createRejectsInProgressWithoutStartDate() {
        ProjectForm form = baseForm("IN_PROGRESS");

        assertThatThrownBy(() -> projectService.createProject(form))
                .isInstanceOf(BusinessException.class)
                .hasMessage("进行中的项目必须填写立项日期");
    }

    @Test
    void createRejectsAwardedWithoutAwardDate() {
        ProjectForm form = baseForm("AWARDED");
        form.setStartDate(LocalDate.of(2025, 1, 10));
        form.setFinishDate(LocalDate.of(2025, 9, 30));

        assertThatThrownBy(() -> projectService.createProject(form))
                .isInstanceOf(BusinessException.class)
                .hasMessage("已获奖项目必须填写立项、结题和获奖日期");
    }

    @Test
    void createInsertsValidProject() {
        ProjectForm form = baseForm("PENDING");
        doAnswer(invocation -> {
            Project project = invocation.getArgument(0);
            project.setId(99L);
            return 1;
        }).when(projectMapper).insert(any(Project.class));

        Long id = projectService.createProject(form);

        assertThat(id).isEqualTo(99L);
    }

    @Test
    void updateMissingProjectThrowsNotFound() {
        when(projectMapper.selectById(999L)).thenReturn(null);

        assertThatThrownBy(() -> projectService.updateProject(999L, baseForm("PENDING")))
                .isInstanceOf(ProjectNotFoundException.class);
    }

    @Test
    void createRejectsTwoLeaders() {
        ProjectForm form = baseForm("PENDING");
        form.getMembers().add(member("LEADER", "李四", "2026001002"));

        assertThatThrownBy(() -> projectService.createProject(form))
                .isInstanceOf(BusinessException.class)
                .hasMessage("项目必须有且只有一名负责人");
    }

    @Test
    void createRejectsDuplicateStudentNumber() {
        ProjectForm form = baseForm("PENDING");
        form.getMembers().add(member("MEMBER", "李四", "2026001001"));

        assertThatThrownBy(() -> projectService.createProject(form))
                .isInstanceOf(BusinessException.class)
                .hasMessage("同一项目内学号不能重复");
    }

    @Test
    void awardedProjectRequiresAchievementTag() {
        ProjectForm form = baseForm("AWARDED");
        form.setStartDate(LocalDate.of(2025, 1, 10));
        form.setFinishDate(LocalDate.of(2025, 9, 30));
        form.setAwardDate(LocalDate.of(2025, 12, 8));

        assertThatThrownBy(() -> projectService.createProject(form))
                .isInstanceOf(BusinessException.class)
                .hasMessage("已获奖项目至少选择一个成果标签");
    }

    @Test
    void deleteMissingProjectThrowsNotFound() {
        when(projectMapper.selectById(999L)).thenReturn(null);

        assertThatThrownBy(() -> projectService.deleteProject(999L))
                .isInstanceOf(ProjectNotFoundException.class);

        verify(projectMapper, never()).deleteById(999L);
    }

    @Test
    void deleteUsesMapperLogicalDelete() {
        Project project = new Project();
        project.setId(4L);
        when(projectMapper.selectById(4L)).thenReturn(project);

        projectService.deleteProject(4L);

        verify(projectMapper).deleteById(4L);
    }

    private ProjectForm baseForm(String status) {
        ProjectForm form = new ProjectForm();
        form.setName("测试项目");
        form.setTrack("科技创新");
        form.setTeamName("测试团队");
        form.setStatus(status);
        form.setMembers(new java.util.ArrayList<>(List.of(member("LEADER", "张三", "2026001001"))));
        return form;
    }

    private ProjectMemberForm member(String role, String name, String studentNo) {
        ProjectMemberForm member = new ProjectMemberForm();
        member.setRole(role);
        member.setName(name);
        member.setStudentNo(studentNo);
        member.setCollege("计算机学院");
        return member;
    }
}

