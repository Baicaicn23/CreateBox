package com.createbox.service;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.createbox.dto.ProjectForm;
import com.createbox.dto.ProjectMemberForm;
import com.createbox.dto.ProjectQuery;
import com.createbox.entity.Project;
import com.createbox.entity.ProjectAchievement;
import com.createbox.entity.ProjectMember;
import com.createbox.enums.AchievementType;
import com.createbox.enums.MemberRole;
import com.createbox.enums.ProjectStatus;
import com.createbox.exception.BusinessException;
import com.createbox.exception.ProjectNotFoundException;
import com.createbox.export.ProjectExportRow;
import com.createbox.mapper.ProjectAchievementMapper;
import com.createbox.mapper.ProjectMapper;
import com.createbox.mapper.ProjectMemberMapper;
import com.createbox.vo.ProjectDetailVO;
import com.createbox.vo.BoardColumnVO;
import com.createbox.vo.ProjectBoardVO;
import com.createbox.vo.ProjectListItemVO;
import com.createbox.vo.ProjectMemberVO;
import com.createbox.vo.PageResult;
import com.createbox.vo.ProjectStatsVO;
import com.createbox.vo.TimelineNodeVO;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.time.LocalDate;
import java.util.Map;
import java.util.stream.Collectors;
import java.time.format.DateTimeFormatter;

/**
 * 项目业务服务。
 * 负责项目读取、保存、业务校验以及多表数据组装。
 */
@Service
public class ProjectService {

    private static final DateTimeFormatter EXPORT_TIME =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final ProjectMapper projectMapper;
    private final ProjectMemberMapper projectMemberMapper;
    private final ProjectAchievementMapper projectAchievementMapper;

    public ProjectService(
            ProjectMapper projectMapper,
            ProjectMemberMapper projectMemberMapper,
            ProjectAchievementMapper projectAchievementMapper
    ) {
        this.projectMapper = projectMapper;
        this.projectMemberMapper = projectMemberMapper;
        this.projectAchievementMapper = projectAchievementMapper;
    }

    /**
     * 查询项目列表。
     * 逻辑删除条件由 MyBatis-Plus 自动追加。
     */
    @Transactional(readOnly = true)
    public PageResult<ProjectListItemVO> listProjects(ProjectQuery query) {
        int pageNo = Math.max(1, query.getPage());
        Page<Project> page = new Page<>(pageNo, 10);
        LambdaQueryWrapper<Project> wrapper = buildFilterQuery(query);

        Page<Project> result = projectMapper.selectPage(page, wrapper);
        // 页码超出结果范围时回到最后一页，避免出现“第 2 / 1 页”的空页面。
        long totalPages = result.getTotal() == 0
                ? 0
                : (result.getTotal() + result.getSize() - 1) / result.getSize();
        if (totalPages > 0 && pageNo > totalPages) {
            pageNo = (int) totalPages;
            result = projectMapper.selectPage(new Page<>(pageNo, 10), wrapper);
        }
        query.setPage(pageNo);
        return new PageResult<>(
                toListItems(result.getRecords()),
                result.getTotal(),
                result.getCurrent(),
                result.getSize()
        );
    }

    /**
     * 看板查询：按四种状态分组，每列最多返回 20 张卡片。
     * 当前项目规模较小，一次查询后在内存分组，避免为四列重复查库。
     */
    @Transactional(readOnly = true)
    public ProjectBoardVO getProjectBoard(ProjectQuery query) {
        List<Project> projects = projectMapper.selectList(buildFilterQuery(query));
        Map<String, List<Project>> grouped = projects.stream()
                .collect(Collectors.groupingBy(Project::getStatus));

        List<Project> displayedProjects = new ArrayList<>();
        for (ProjectStatus status : ProjectStatus.values()) {
            displayedProjects.addAll(
                    grouped.getOrDefault(status.getCode(), List.of())
                            .stream()
                            .limit(20)
                            .toList()
            );
        }
        Map<Long, ProjectListItemVO> itemMap = toListItems(displayedProjects).stream()
                .collect(Collectors.toMap(ProjectListItemVO::getId, item -> item));

        List<BoardColumnVO> columns = new ArrayList<>();
        for (ProjectStatus status : ProjectStatus.values()) {
            List<Project> statusProjects = grouped.getOrDefault(status.getCode(), List.of());
            List<ProjectListItemVO> cards = statusProjects.stream()
                    .limit(20)
                    .map(project -> itemMap.get(project.getId()))
                    .toList();
            columns.add(new BoardColumnVO(
                    status.getCode(),
                    status.getLabel(),
                    statusProjects.size(),
                    cards
            ));
        }
        return new ProjectBoardVO(columns);
    }

    /**
     * 列表顶部统计不受筛选条件影响。
     */
    @Transactional(readOnly = true)
    public ProjectStatsVO getProjectStats() {
        long total = projectMapper.selectCount(null);
        long inProgress = projectMapper.selectCount(
                Wrappers.<Project>lambdaQuery()
                        .eq(Project::getStatus, ProjectStatus.IN_PROGRESS.getCode())
        );
        long awarded = projectMapper.selectCount(
                Wrappers.<Project>lambdaQuery()
                        .eq(Project::getStatus, ProjectStatus.AWARDED.getCode())
        );
        return new ProjectStatsVO(total, inProgress, awarded, projectMapper.countDistinctMembers());
    }

    /**
     * 获取赛道筛选下拉框的建议值。
     */
    @Transactional(readOnly = true)
    public List<String> listTracks() {
        return projectMapper.selectDistinctTracks();
    }

    /**
     * 导出前先判断条数，避免生成超大文件。
     */
    @Transactional(readOnly = true)
    public long countProjectsForExport(ProjectQuery query) {
        return projectMapper.selectCount(buildFilterQuery(query));
    }

    /**
     * 查询当前筛选条件下的全部项目，并转换成 Excel 行。
     */
    @Transactional(readOnly = true)
    public List<ProjectExportRow> listProjectsForExport(ProjectQuery query) {
        List<Project> projects = projectMapper.selectList(buildFilterQuery(query));
        List<ProjectListItemVO> items = toListItems(projects);
        List<ProjectExportRow> rows = new ArrayList<>();
        for (int i = 0; i < items.size(); i++) {
            ProjectListItemVO item = items.get(i);
            ProjectExportRow row = new ProjectExportRow();
            row.setIndex(i + 1);
            row.setName(safeExcelText(item.getName()));
            row.setTrack(safeExcelText(item.getTrack()));
            row.setTeamName(safeExcelText(item.getTeamName()));
            row.setStatusLabel(safeExcelText(item.getStatusLabel()));
            row.setStartDate(item.getStartDate() == null ? "" : item.getStartDate().toString());
            row.setFinishDate(item.getFinishDate() == null ? "" : item.getFinishDate().toString());
            row.setLeaderName(safeExcelText(item.getLeaderName()));
            row.setMemberCount(item.getMemberCount());
            row.setAchievementLabels(safeExcelText(String.join("、", item.getAchievementLabels())));
            row.setUpdatedAt(item.getUpdatedAt() == null
                    ? ""
                    : item.getUpdatedAt().format(EXPORT_TIME));
            rows.add(row);
        }
        return rows;
    }

    private LambdaQueryWrapper<Project> buildFilterQuery(ProjectQuery query) {
        LambdaQueryWrapper<Project> wrapper = Wrappers.lambdaQuery();
        String keyword = trimToNull(query.getKeyword());
        String track = trimToNull(query.getTrack());
        ProjectStatus status = ProjectStatus.fromCode(query.getStatus());
        AchievementType achievement = AchievementType.fromCode(query.getAchievement());

        if (keyword != null) {
            wrapper.and(w -> w.like(Project::getName, keyword)
                    .or()
                    .like(Project::getTeamName, keyword));
        }
        if (track != null) {
            wrapper.eq(Project::getTrack, track);
        }
        if (status != null) {
            wrapper.eq(Project::getStatus, status.getCode());
        }
        if (achievement != null) {
            wrapper.exists(
                    "SELECT 1 FROM project_achievement pa WHERE pa.project_id = project.id AND pa.type = {0}",
                    achievement.getCode()
            );
        }
        wrapper.orderByDesc(Project::getUpdatedAt).orderByDesc(Project::getId);
        return wrapper;
    }

    /**
     * 新增项目：先校验业务规则，再写入项目主表。
     */
    @Transactional
    public Long createProject(ProjectForm form) {
        validateBusinessRules(form);
        List<ProjectMemberForm> members = validateMembers(form);
        List<String> achievementTypes = validateAchievements(form);

        Project project = new Project();
        project.setName(trim(form.getName()));
        project.setTrack(trim(form.getTrack()));
        project.setTeamName(trim(form.getTeamName()));
        project.setStatus(form.getStatus());
        project.setStartDate(form.getStartDate());
        project.setMidtermDate(form.getMidtermDate());
        project.setFinishDate(form.getFinishDate());
        project.setAwardDate(form.getAwardDate());
        project.setDescription(trimToNull(form.getDescription()));
        projectMapper.insert(project);
        insertMembers(project.getId(), members);
        insertAchievements(project.getId(), achievementTypes);
        return project.getId();
    }

    /**
     * 更新项目。
     * 使用显式 set 的更新方式，保证清空日期或简介时可以写入 NULL。
     */
    @Transactional
    public void updateProject(Long id, ProjectForm form) {
        Project existing = projectMapper.selectById(id);
        if (existing == null) {
            throw new ProjectNotFoundException("项目不存在或已删除");
        }
        validateBusinessRules(form);
        List<ProjectMemberForm> members = validateMembers(form);
        List<String> achievementTypes = validateAchievements(form);

        // 用显式 set 更新，确保编辑时清空日期或简介也会写入 NULL。
        projectMapper.update(null, Wrappers.<Project>lambdaUpdate()
                .eq(Project::getId, id)
                .set(Project::getName, trim(form.getName()))
                .set(Project::getTrack, trim(form.getTrack()))
                .set(Project::getTeamName, trim(form.getTeamName()))
                .set(Project::getStatus, form.getStatus())
                .set(Project::getStartDate, form.getStartDate())
                .set(Project::getMidtermDate, form.getMidtermDate())
                .set(Project::getFinishDate, form.getFinishDate())
                .set(Project::getAwardDate, form.getAwardDate())
                .set(Project::getDescription, trimToNull(form.getDescription())));

        // 成员和标签采用全量替换：先删旧关联，再写入本次表单的完整集合。
        projectMemberMapper.delete(
                Wrappers.<ProjectMember>lambdaQuery().eq(ProjectMember::getProjectId, id)
        );
        projectAchievementMapper.delete(
                Wrappers.<ProjectAchievement>lambdaQuery().eq(ProjectAchievement::getProjectId, id)
        );
        insertMembers(id, members);
        insertAchievements(id, achievementTypes);
    }

    /**
     * 逻辑删除项目。
     * 成员和成果记录保留，后续查询通过 project.deleted 过滤。
     */
    @Transactional
    public void deleteProject(Long id) {
        Project project = projectMapper.selectById(id);
        if (project == null) {
            throw new ProjectNotFoundException("项目不存在或已删除");
        }
        projectMapper.deleteById(id);
    }

    /**
     * 将数据库项目转换成编辑表单，供页面回显。
     */
    @Transactional(readOnly = true)
    public ProjectForm getProjectForm(Long id) {
        Project project = projectMapper.selectById(id);
        if (project == null) {
            throw new ProjectNotFoundException("项目不存在或已删除");
        }

        ProjectForm form = new ProjectForm();
        form.setId(project.getId());
        form.setName(project.getName());
        form.setTrack(project.getTrack());
        form.setTeamName(project.getTeamName());
        form.setStatus(project.getStatus());
        form.setStartDate(project.getStartDate());
        form.setMidtermDate(project.getMidtermDate());
        form.setFinishDate(project.getFinishDate());
        form.setAwardDate(project.getAwardDate());
        form.setDescription(project.getDescription());
        form.setMembers(loadMemberForms(id));
        form.setAchievementTypes(loadAchievementTypes(id));
        return form;
    }

    /**
     * 查询项目详情，并组合成员、成果和时间线。
     */
    @Transactional(readOnly = true)
    public ProjectDetailVO getProjectDetail(Long id) {
        // 详情页需要项目主表、成员和成果三部分数据，由 Service 统一组装成页面模型。
        Project project = projectMapper.selectById(id);
        if (project == null) {
            throw new ProjectNotFoundException("项目不存在或已删除");
        }

        List<ProjectMember> members = projectMemberMapper.selectList(
                Wrappers.<ProjectMember>lambdaQuery()
                        .eq(ProjectMember::getProjectId, id)
        );
        List<ProjectAchievement> achievements = projectAchievementMapper.selectList(
                Wrappers.<ProjectAchievement>lambdaQuery()
                        .eq(ProjectAchievement::getProjectId, id)
                        .orderByAsc(ProjectAchievement::getId)
        );

        ProjectStatus status = ProjectStatus.fromCode(project.getStatus());
        ProjectDetailVO detail = new ProjectDetailVO();
        detail.setId(project.getId());
        detail.setName(project.getName());
        detail.setTrack(project.getTrack());
        detail.setTeamName(project.getTeamName());
        detail.setStatusCode(project.getStatus());
        detail.setStatusLabel(status == null ? "未知" : status.getLabel());
        detail.setStartDate(project.getStartDate());
        detail.setMidtermDate(project.getMidtermDate());
        detail.setFinishDate(project.getFinishDate());
        detail.setAwardDate(project.getAwardDate());
        detail.setDescription(project.getDescription());
        detail.setMembers(toMemberVOs(members));
        detail.setAchievementLabels(toAchievementLabels(achievements));
        detail.setTimeline(buildTimeline(project));
        return detail;
    }

    private ProjectListItemVO toListItem(Project project) {
        ProjectStatus status = ProjectStatus.fromCode(project.getStatus());
        ProjectListItemVO item = new ProjectListItemVO();
        item.setId(project.getId());
        item.setName(project.getName());
        item.setTrack(project.getTrack());
        item.setTeamName(project.getTeamName());
        item.setStatusCode(project.getStatus());
        item.setStatusLabel(status == null ? "未知" : status.getLabel());
        item.setStartDate(project.getStartDate());
        item.setFinishDate(project.getFinishDate());
        item.setUpdatedAt(project.getUpdatedAt());
        return item;
    }

    /**
     * 批量装配列表关联数据，避免每个项目单独查询一次成员和成果。
     */
    private List<ProjectListItemVO> toListItems(List<Project> projects) {
        if (projects.isEmpty()) {
            return List.of();
        }

        List<Long> projectIds = projects.stream().map(Project::getId).toList();
        List<ProjectMember> members = projectMemberMapper.selectList(
                Wrappers.<ProjectMember>lambdaQuery().in(ProjectMember::getProjectId, projectIds)
        );
        List<ProjectAchievement> achievements = projectAchievementMapper.selectList(
                Wrappers.<ProjectAchievement>lambdaQuery().in(ProjectAchievement::getProjectId, projectIds)
        );

        Map<Long, List<ProjectMember>> membersByProject = members.stream()
                .collect(Collectors.groupingBy(ProjectMember::getProjectId));
        Map<Long, List<ProjectAchievement>> achievementsByProject = achievements.stream()
                .collect(Collectors.groupingBy(ProjectAchievement::getProjectId));

        return projects.stream()
                .map(project -> {
                    ProjectListItemVO item = toListItem(project);
                    List<ProjectMember> projectMembers = membersByProject.getOrDefault(project.getId(), List.of());
                    item.setMemberCount(projectMembers.size());
                    item.setLeaderName(projectMembers.stream()
                            .filter(member -> MemberRole.LEADER.getCode().equals(member.getRole()))
                            .map(ProjectMember::getName)
                            .findFirst()
                            .orElse("—"));
                    item.setAchievementLabels(toAchievementLabels(
                            achievementsByProject.getOrDefault(project.getId(), List.of())
                    ));
                    return item;
                })
                .toList();
    }

    /**
     * 校验日期顺序和状态对日期的要求。
     */
    private void validateBusinessRules(ProjectForm form) {
        ProjectStatus status = ProjectStatus.fromCode(form.getStatus());
        if (status == null) {
            throw new BusinessException("项目状态不正确");
        }

        LocalDate start = form.getStartDate();
        LocalDate midterm = form.getMidtermDate();
        LocalDate finish = form.getFinishDate();
        LocalDate award = form.getAwardDate();

        // 后续日期依赖立项日期，不能出现没有立项却有结题或获奖的记录。
        if ((midterm != null || finish != null || award != null) && start == null) {
            throw new BusinessException("填写中期、结题或获奖日期时，必须先填写立项日期");
        }
        if (start != null && midterm != null && midterm.isBefore(start)) {
            throw new BusinessException("中期检查日期不能早于立项日期");
        }
        if (start != null && finish != null && finish.isBefore(start)) {
            throw new BusinessException("结题日期不能早于立项日期");
        }
        if (midterm != null && finish != null && finish.isBefore(midterm)) {
            throw new BusinessException("结题日期不能早于中期检查日期");
        }
        if (start != null && award != null && award.isBefore(start)) {
            throw new BusinessException("获奖日期不能早于立项日期");
        }
        // 不同状态对日期有最低要求，规则放在 Service 方便后续其他入口复用。
        if (status == ProjectStatus.IN_PROGRESS && start == null) {
            throw new BusinessException("进行中的项目必须填写立项日期");
        }
        if (status == ProjectStatus.COMPLETED && (start == null || finish == null)) {
            throw new BusinessException("已结题项目必须填写立项日期和结题日期");
        }
        // 成果标签是否为空，在“成员与成果”任务接入标签表单后再校验。
        if (status == ProjectStatus.AWARDED && (start == null || finish == null || award == null)) {
            throw new BusinessException("已获奖项目必须填写立项、结题和获奖日期");
        }
    }

    private List<ProjectMemberForm> validateMembers(ProjectForm form) {
        // 成员规则：至少一人、有且只有一名负责人、同学号不能在同一项目重复。
        List<ProjectMemberForm> members = form.getMembers() == null
                ? List.of()
                : form.getMembers().stream().filter(Objects::nonNull).toList();
        if (members.isEmpty()) {
            throw new BusinessException("至少填写一名项目成员");
        }

        int leaderCount = 0;
        Set<String> studentNos = new HashSet<>();
        for (ProjectMemberForm member : members) {
            MemberRole role = MemberRole.fromCode(member.getRole());
            if (role == null) {
                throw new BusinessException("成员角色不正确");
            }
            if (role == MemberRole.LEADER) {
                leaderCount++;
            }
            String studentNo = trim(member.getStudentNo());
            if (!studentNos.add(studentNo)) {
                throw new BusinessException("同一项目内学号不能重复");
            }
        }
        if (leaderCount != 1) {
            throw new BusinessException("项目必须有且只有一名负责人");
        }
        return members;
    }

    private List<String> validateAchievements(ProjectForm form) {
        // 成果标签去重后保存；已获奖项目至少需要一个成果标签。
        Set<String> types = new LinkedHashSet<>();
        if (form.getAchievementTypes() != null) {
            for (String code : form.getAchievementTypes()) {
                if (code == null || code.isBlank()) {
                    continue;
                }
                AchievementType type = AchievementType.fromCode(code);
                if (type == null) {
                    throw new BusinessException("成果标签不正确");
                }
                types.add(type.getCode());
            }
        }
        if (ProjectStatus.AWARDED.name().equals(form.getStatus()) && types.isEmpty()) {
            throw new BusinessException("已获奖项目至少选择一个成果标签");
        }
        return new ArrayList<>(types);
    }

    private void insertMembers(Long projectId, List<ProjectMemberForm> members) {
        for (ProjectMemberForm memberForm : members) {
            ProjectMember member = new ProjectMember();
            member.setProjectId(projectId);
            member.setRole(memberForm.getRole());
            member.setName(trim(memberForm.getName()));
            member.setStudentNo(trim(memberForm.getStudentNo()));
            member.setCollege(trim(memberForm.getCollege()));
            projectMemberMapper.insert(member);
        }
    }

    private void insertAchievements(Long projectId, List<String> types) {
        for (String type : types) {
            ProjectAchievement achievement = new ProjectAchievement();
            achievement.setProjectId(projectId);
            achievement.setType(type);
            projectAchievementMapper.insert(achievement);
        }
    }

    private List<ProjectMemberForm> loadMemberForms(Long projectId) {
        List<ProjectMember> members = projectMemberMapper.selectList(
                Wrappers.<ProjectMember>lambdaQuery()
                        .eq(ProjectMember::getProjectId, projectId)
        );
        List<ProjectMemberForm> result = new ArrayList<>();
        for (ProjectMember member : members) {
            ProjectMemberForm form = new ProjectMemberForm();
            form.setRole(member.getRole());
            form.setName(member.getName());
            form.setStudentNo(member.getStudentNo());
            form.setCollege(member.getCollege());
            result.add(form);
        }
        if (result.isEmpty()) {
            // 编辑历史数据时即使没有成员，也保留一行空表单供用户补充。
            result.add(new ProjectMemberForm());
        }
        return result;
    }

    private List<String> loadAchievementTypes(Long projectId) {
        return projectAchievementMapper.selectList(
                        Wrappers.<ProjectAchievement>lambdaQuery()
                                .eq(ProjectAchievement::getProjectId, projectId)
                                .orderByAsc(ProjectAchievement::getId)
                ).stream()
                .map(ProjectAchievement::getType)
                .toList();
    }

    private String trim(String value) {
        return value == null ? null : value.trim();
    }

    private String trimToNull(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim();
    }

    private String safeExcelText(String value) {
        if (value == null || value.isEmpty()) {
            return "";
        }
        char first = value.charAt(0);
        // 防止以公式符号开头的文本被 Excel 当成公式执行。
        if (first == '=' || first == '+' || first == '-' || first == '@') {
            return "'" + value;
        }
        return value;
    }

    private List<ProjectMemberVO> toMemberVOs(List<ProjectMember> members) {
        List<ProjectMemberVO> result = new ArrayList<>();
        for (ProjectMember member : members) {
            MemberRole role = MemberRole.fromCode(member.getRole());
            ProjectMemberVO item = new ProjectMemberVO();
            item.setName(member.getName());
            item.setStudentNo(member.getStudentNo());
            item.setCollege(member.getCollege());
            item.setRoleCode(member.getRole());
            item.setRoleLabel(role == null ? "未知" : role.getLabel());
            result.add(item);
        }
        result.sort(Comparator
                .comparingInt((ProjectMemberVO member) -> roleRank(member.getRoleCode()))
                .thenComparing(ProjectMemberVO::getName));
        return result;
    }

    private int roleRank(String roleCode) {
        if ("LEADER".equals(roleCode)) {
            return 0;
        }
        if ("CORE".equals(roleCode)) {
            return 1;
        }
        return 2;
    }

    private List<String> toAchievementLabels(List<ProjectAchievement> achievements) {
        List<String> result = new ArrayList<>();
        for (ProjectAchievement achievement : achievements) {
            AchievementType type = AchievementType.fromCode(achievement.getType());
            result.add(type == null ? "未知" : type.getLabel());
        }
        return result;
    }

    private List<TimelineNodeVO> buildTimeline(Project project) {
        List<TimelineNodeVO> timeline = new ArrayList<>();
        timeline.add(new TimelineNodeVO("立项", project.getStartDate()));
        timeline.add(new TimelineNodeVO("中期检查", project.getMidtermDate()));
        timeline.add(new TimelineNodeVO("结题", project.getFinishDate()));
        timeline.add(new TimelineNodeVO("获奖", project.getAwardDate()));
        // 有日期的节点按时间升序；空日期统一排在最后，稳定排序保留四个节点的原始顺序。
        timeline.sort(Comparator.comparing(
                TimelineNodeVO::getDate,
                Comparator.nullsLast(Comparator.naturalOrder())
        ));
        return timeline;
    }
}

