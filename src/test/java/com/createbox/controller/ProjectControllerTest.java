package com.createbox.controller;

import com.createbox.dto.ProjectForm;
import com.createbox.dto.ProjectQuery;
import com.createbox.exception.BusinessException;
import com.createbox.exception.ProjectNotFoundException;
import com.createbox.export.ProjectExcelExporter;
import com.createbox.service.ProjectService;
import com.createbox.vo.ProjectDetailVO;
import com.createbox.vo.ProjectListItemVO;
import com.createbox.vo.ProjectMemberVO;
import com.createbox.vo.BoardColumnVO;
import com.createbox.vo.ProjectBoardVO;
import com.createbox.vo.PageResult;
import com.createbox.vo.ProjectStatsVO;
import com.createbox.vo.TimelineNodeVO;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;
import jakarta.servlet.http.HttpServletResponse;

import java.time.LocalDate;
import java.util.List;

import static org.hamcrest.Matchers.containsString;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

/**
 * 项目页面的控制器测试：覆盖列表、详情、新增、编辑和错误提示。
 */
@WebMvcTest(ProjectController.class)
class ProjectControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ProjectService projectService;

    @MockBean
    private ProjectExcelExporter projectExcelExporter;

    @Test
    void projectListShowsSeededProject() throws Exception {
        ProjectListItemVO project = new ProjectListItemVO();
        project.setId(1L);
        project.setName("智慧农业监测平台");
        project.setTrack("科技创新");
        project.setTeamName("绿野先锋队");
        project.setStatusCode("IN_PROGRESS");
        project.setStatusLabel("进行中");
        project.setStartDate(LocalDate.of(2026, 3, 1));
        project.setLeaderName("林晓雨");
        project.setMemberCount(2);
        project.setAchievementLabels(List.of("开源项目"));

        when(projectService.listProjects(any(ProjectQuery.class)))
                .thenReturn(new PageResult<>(List.of(project), 1, 1, 10));
        when(projectService.getProjectStats()).thenReturn(new ProjectStatsVO(1, 1, 0, 2));
        when(projectService.listTracks()).thenReturn(List.of("科技创新"));

        mockMvc.perform(get("/projects"))
                .andExpect(status().isOk())
                .andExpect(view().name("projects/list"))
                .andExpect(model().attributeExists("pageResult", "stats", "trackOptions"))
                .andExpect(content().string(containsString("智慧农业监测平台")))
                .andExpect(content().string(containsString("进行中")))
                .andExpect(content().string(containsString("林晓雨")));
    }

    @Test
    void projectListShowsEmptyState() throws Exception {
        when(projectService.listProjects(any(ProjectQuery.class)))
                .thenReturn(new PageResult<>(List.of(), 0, 1, 10));
        when(projectService.getProjectStats()).thenReturn(new ProjectStatsVO(0, 0, 0, 0));
        when(projectService.listTracks()).thenReturn(List.of());

        mockMvc.perform(get("/projects"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("没有符合条件的项目")));
    }

    @Test
    void projectDetailShowsMembersAchievementsAndTimeline() throws Exception {
        ProjectMemberVO member = new ProjectMemberVO();
        member.setName("赵文博");
        member.setStudentNo("2023004001");
        member.setCollege("数字媒体学院");
        member.setRoleCode("LEADER");
        member.setRoleLabel("项目负责人");

        ProjectDetailVO detail = new ProjectDetailVO();
        detail.setId(4L);
        detail.setName("文物数字化修复");
        detail.setTrack("科技创新");
        detail.setTeamName("数字文保队");
        detail.setStatusCode("AWARDED");
        detail.setStatusLabel("已获奖");
        detail.setDescription("面向地方文物的数字化采集与修复展示。");
        detail.setMembers(List.of(member));
        detail.setAchievementLabels(List.of("竞赛奖项", "专利"));
        detail.setTimeline(List.of(
                new TimelineNodeVO("立项", LocalDate.of(2025, 1, 10)),
                new TimelineNodeVO("结题", LocalDate.of(2025, 9, 30))
        ));

        when(projectService.getProjectDetail(4L)).thenReturn(detail);

        mockMvc.perform(get("/projects/4"))
                .andExpect(status().isOk())
                .andExpect(view().name("projects/detail"))
                .andExpect(model().attributeExists("project"))
                .andExpect(content().string(containsString("文物数字化修复")))
                .andExpect(content().string(containsString("赵文博")))
                .andExpect(content().string(containsString("竞赛奖项")))
                .andExpect(content().string(containsString("立项")));
    }

    @Test
    void missingProjectReturnsNotFound() throws Exception {
        when(projectService.getProjectDetail(999L))
                .thenThrow(new ProjectNotFoundException("项目不存在或已删除"));

        mockMvc.perform(get("/projects/999"))
                .andExpect(status().isNotFound());
    }

    @Test
    void boardDisplaysFourStatusColumns() throws Exception {
        ProjectListItemVO project = new ProjectListItemVO();
        project.setId(1L);
        project.setName("智慧农业监测平台");
        project.setTeamName("绿野先锋队");
        project.setTrack("科技创新");
        project.setLeaderName("林晓雨");
        project.setAchievementLabels(List.of("开源项目"));

        ProjectBoardVO board = new ProjectBoardVO(List.of(
                new BoardColumnVO("PENDING", "待立项", 0, List.of()),
                new BoardColumnVO("IN_PROGRESS", "进行中", 1, List.of(project)),
                new BoardColumnVO("COMPLETED", "已结题", 0, List.of()),
                new BoardColumnVO("AWARDED", "已获奖", 0, List.of())
        ));
        when(projectService.getProjectBoard(any(ProjectQuery.class))).thenReturn(board);
        when(projectService.listTracks()).thenReturn(List.of("科技创新"));

        mockMvc.perform(get("/projects/board"))
                .andExpect(status().isOk())
                .andExpect(view().name("projects/board"))
                .andExpect(content().string(containsString("待立项")))
                .andExpect(content().string(containsString("进行中")))
                .andExpect(content().string(containsString("已结题")))
                .andExpect(content().string(containsString("已获奖")))
                .andExpect(content().string(containsString("智慧农业监测平台")));
    }

    @Test
    void newProjectFormIsRendered() throws Exception {
        mockMvc.perform(get("/projects/new"))
                .andExpect(status().isOk())
                .andExpect(view().name("projects/form"))
                .andExpect(model().attributeExists("projectForm", "statuses"))
                .andExpect(content().string(containsString("新增项目")));
    }

    @Test
    void validCreateRedirectsToDetail() throws Exception {
        when(projectService.createProject(any(ProjectForm.class))).thenReturn(12L);

        mockMvc.perform(post("/projects")
                        .param("name", "测试项目")
                        .param("track", "科技创新")
                        .param("teamName", "测试团队")
                        .param("status", "PENDING")
                        .param("members[0].role", "LEADER")
                        .param("members[0].name", "张三")
                        .param("members[0].studentNo", "2026001001")
                        .param("members[0].college", "计算机学院"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/projects/12"))
                .andExpect(flash().attribute("successMessage", "项目创建成功"));
    }

    @Test
    void invalidCreateReturnsFormWithoutCallingService() throws Exception {
        mockMvc.perform(post("/projects")
                        .param("name", " ")
                        .param("track", "")
                        .param("teamName", "")
                        .param("status", ""))
                .andExpect(status().isOk())
                .andExpect(view().name("projects/form"))
                .andExpect(model().attributeHasFieldErrors(
                        "projectForm", "name", "track", "teamName", "status"
                ));

        verify(projectService, never()).createProject(any(ProjectForm.class));
    }

    @Test
    void editFormShowsExistingProject() throws Exception {
        ProjectForm form = new ProjectForm();
        form.setId(4L);
        form.setName("文物数字化修复");
        form.setTrack("科技创新");
        form.setTeamName("数字文保队");
        form.setStatus("AWARDED");
        when(projectService.getProjectForm(4L)).thenReturn(form);

        mockMvc.perform(get("/projects/4/edit"))
                .andExpect(status().isOk())
                .andExpect(view().name("projects/form"))
                .andExpect(content().string(containsString("编辑项目")))
                .andExpect(content().string(containsString("文物数字化修复")));
    }

    @Test
    void validUpdateRedirectsToDetail() throws Exception {
        mockMvc.perform(post("/projects/4")
                        .param("id", "4")
                        .param("name", "文物数字化修复")
                        .param("track", "科技创新")
                        .param("teamName", "数字文保队")
                        .param("status", "COMPLETED")
                        .param("startDate", "2025-01-10")
                        .param("finishDate", "2025-09-30")
                        .param("members[0].role", "LEADER")
                        .param("members[0].name", "赵文博")
                        .param("members[0].studentNo", "2023004001")
                        .param("members[0].college", "数字媒体学院"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/projects/4"));

        verify(projectService).updateProject(eq(4L), any(ProjectForm.class));
    }

    @Test
    void businessRuleErrorIsShownOnForm() throws Exception {
        when(projectService.createProject(any(ProjectForm.class)))
                .thenThrow(new BusinessException("结题日期不能早于立项日期"));

        mockMvc.perform(post("/projects")
                        .param("name", "错误日期项目")
                        .param("track", "科技创新")
                        .param("teamName", "测试团队")
                        .param("status", "COMPLETED")
                        .param("startDate", "2026-05-01")
                        .param("finishDate", "2026-01-01")
                        .param("members[0].role", "LEADER")
                        .param("members[0].name", "张三")
                        .param("members[0].studentNo", "2026001001")
                        .param("members[0].college", "计算机学院"))
                .andExpect(status().isOk())
                .andExpect(view().name("projects/form"))
                .andExpect(content().string(containsString("结题日期不能早于立项日期")));
    }

    @Test
    void exportCallsExporterForCurrentFilters() throws Exception {
        when(projectService.countProjectsForExport(any(ProjectQuery.class))).thenReturn(1L);
        when(projectService.listProjectsForExport(any(ProjectQuery.class))).thenReturn(List.of());

        mockMvc.perform(get("/projects/export").param("keyword", "农业"))
                .andExpect(status().isOk());

        verify(projectExcelExporter).export(anyList(), any(HttpServletResponse.class));
    }

    @Test
    void exportRejectsMoreThanFiveThousandRows() throws Exception {
        when(projectService.countProjectsForExport(any(ProjectQuery.class))).thenReturn(5001L);

        mockMvc.perform(get("/projects/export").param("keyword", "农业"))
                .andExpect(status().is3xxRedirection())
                .andExpect(flash().attribute(
                        "errorMessage",
                        "导出数据超过 5000 条，请缩小筛选范围"
                ));

        verify(projectExcelExporter, never()).export(anyList(), any(HttpServletResponse.class));
    }

    @Test
    void deleteRedirectsToListWithSuccessMessage() throws Exception {
        mockMvc.perform(post("/projects/4/delete"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/projects"))
                .andExpect(flash().attribute("successMessage", "项目删除成功"));

        verify(projectService).deleteProject(4L);
    }

    @Test
    void deleteMissingProjectReturnsNotFound() throws Exception {
        doThrow(new ProjectNotFoundException("项目不存在或已删除"))
                .when(projectService).deleteProject(999L);

        mockMvc.perform(post("/projects/999/delete"))
                .andExpect(status().isNotFound());
    }
}

