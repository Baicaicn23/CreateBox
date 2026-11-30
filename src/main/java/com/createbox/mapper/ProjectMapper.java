package com.createbox.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.createbox.entity.Project;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 项目主表数据库访问接口，通用 CRUD 由 MyBatis-Plus 提供。
 */
@Mapper
public interface ProjectMapper extends BaseMapper<Project> {

    /**
     * 获取筛选下拉框中的赛道建议值。
     */
    @Select("SELECT DISTINCT track FROM project WHERE deleted = 0 ORDER BY track")
    List<String> selectDistinctTracks();

    /**
     * 统计未删除项目中去重后的成员人数。
     */
    @Select("""
            SELECT COUNT(DISTINCT pm.student_no)
            FROM project_member pm
            JOIN project p ON p.id = pm.project_id
            WHERE p.deleted = 0
            """)
    long countDistinctMembers();
}

