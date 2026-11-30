package com.createbox.controller;

import com.createbox.dto.ProjectForm;
import com.createbox.dto.ProjectQuery;
import com.createbox.enums.AchievementType;
import com.createbox.enums.MemberRole;
import com.createbox.enums.ProjectStatus;
import com.createbox.exception.BusinessException;
import com.createbox.export.ProjectExcelExporter;
import com.createbox.service.ProjectService;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.IOException;

/**
 * 项目页面控制器。
 * 负责接收页面请求、完成表单绑定，并把业务逻辑交给 ProjectService。
 */
@Controller
@RequestMapping("/projects")
public class ProjectController {

    private final ProjectService projectService;
    private final ProjectExcelExporter projectExcelExporter;

    public ProjectController(
            ProjectService projectService,
            ProjectExcelExporter projectExcelExporter
    ) {
        this.projectService = projectService;
        this.projectExcelExporter = projectExcelExporter;
    }

    /**
     * 项目列表：接收筛选条件，返回当前页数据和顶部统计。
     */
    @GetMapping
    public String list(@ModelAttribute("projectQuery") ProjectQuery query, Model model) {
        model.addAttribute("pageResult", projectService.listProjects(query));
        model.addAttribute("stats", projectService.getProjectStats());
        model.addAttribute("trackOptions", projectService.listTracks());
        model.addAttribute("statuses", ProjectStatus.values());
        model.addAttribute("achievementOptions", AchievementType.values());
        return "projects/list";
    }

    /**
     * 进度看板：按四个状态分栏展示项目。
     */
    @GetMapping("/board")
    public String board(@ModelAttribute("projectQuery") ProjectQuery query, Model model) {
        model.addAttribute("board", projectService.getProjectBoard(query));
        model.addAttribute("trackOptions", projectService.listTracks());
        model.addAttribute("achievementOptions", AchievementType.values());
        return "projects/board";
    }

    /**
     * 按当前筛选条件导出项目清单。
     * 超过 5000 条时回到列表，避免生成过大的文件。
     */
    @GetMapping("/export")
    public String export(
            @ModelAttribute("projectQuery") ProjectQuery query,
            HttpServletResponse response,
            RedirectAttributes redirectAttributes
    ) throws IOException {
        if (projectService.countProjectsForExport(query) > 5000) {
            redirectAttributes.addFlashAttribute("errorMessage", "导出数据超过 5000 条，请缩小筛选范围");
            addFilterAttributes(redirectAttributes, query);
            return "redirect:/projects";
        }
        projectExcelExporter.export(projectService.listProjectsForExport(query), response);
        return null;
    }

    /**
     * 项目详情：按 ID 查询项目、成员、成果和时间线。
     */
    @GetMapping("/{id}")
    public String detail(@PathVariable Long id, Model model) {
        model.addAttribute("project", projectService.getProjectDetail(id));
        return "projects/detail";
    }

    /**
     * 显示新增项目表单。
     */
    @GetMapping("/new")
    public String createForm(Model model) {
        prepareForm(model, new ProjectForm(), "create");
        return "projects/form";
    }

    /**
     * 接收新增表单。
     * 字段校验失败时留在表单页；业务校验失败时把错误挂到表单全局错误。
     */
    @PostMapping
    public String create(
            @Valid @ModelAttribute("projectForm") ProjectForm form,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes
    ) {
        if (!bindingResult.hasErrors()) {
            try {
                Long id = projectService.createProject(form);
                redirectAttributes.addFlashAttribute("successMessage", "项目创建成功");
                return "redirect:/projects/" + id;
            } catch (BusinessException ex) {
                bindingResult.reject("business", ex.getMessage());
            }
        }
        prepareForm(model, form, "create");
        return "projects/form";
    }

    /**
     * 显示编辑表单，并回显原项目数据。
     */
    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, Model model) {
        prepareForm(model, projectService.getProjectForm(id), "edit");
        return "projects/form";
    }

    /**
     * 接收编辑表单。
     */
    @PostMapping("/{id}")
    public String update(
            @PathVariable Long id,
            @Valid @ModelAttribute("projectForm") ProjectForm form,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes
    ) {
        if (!bindingResult.hasErrors()) {
            try {
                projectService.updateProject(id, form);
                redirectAttributes.addFlashAttribute("successMessage", "项目更新成功");
                return "redirect:/projects/" + id;
            } catch (BusinessException ex) {
                bindingResult.reject("business", ex.getMessage());
            }
        }
        prepareForm(model, form, "edit");
        return "projects/form";
    }

    /**
     * 删除项目：只做逻辑删除，成功后返回列表。
     */
    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        projectService.deleteProject(id);
        redirectAttributes.addFlashAttribute("successMessage", "项目删除成功");
        return "redirect:/projects";
    }

    /**
     * 表单页公共数据：表单对象、状态选项和页面模式。
     */
    private void prepareForm(Model model, ProjectForm form, String mode) {
        model.addAttribute("projectForm", form);
        model.addAttribute("statuses", ProjectStatus.values());
        model.addAttribute("roles", MemberRole.values());
        model.addAttribute("achievementOptions", AchievementType.values());
        model.addAttribute("mode", mode);
    }

    private void addFilterAttributes(RedirectAttributes redirectAttributes, ProjectQuery query) {
        if (query.getKeyword() != null && !query.getKeyword().isBlank()) {
            redirectAttributes.addAttribute("keyword", query.getKeyword());
        }
        if (query.getTrack() != null && !query.getTrack().isBlank()) {
            redirectAttributes.addAttribute("track", query.getTrack());
        }
        if (query.getStatus() != null && !query.getStatus().isBlank()) {
            redirectAttributes.addAttribute("status", query.getStatus());
        }
        if (query.getAchievement() != null && !query.getAchievement().isBlank()) {
            redirectAttributes.addAttribute("achievement", query.getAchievement());
        }
    }
}

