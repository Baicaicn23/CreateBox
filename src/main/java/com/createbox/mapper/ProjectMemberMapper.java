package com.createbox.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.createbox.entity.ProjectMember;
import org.apache.ibatis.annotations.Mapper;

/**
 * 项目成员表数据库访问接口。
 */
@Mapper
public interface ProjectMemberMapper extends BaseMapper<ProjectMember> {
}

