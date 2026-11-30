package com.createbox.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * 项目成员表单，嵌套在 ProjectForm.members 中。
 */
public class ProjectMemberForm {

    @NotBlank(message = "请选择成员角色")
    private String role;

    @NotBlank(message = "成员姓名不能为空")
    @Size(max = 50, message = "成员姓名不能超过 50 个字符")
    private String name;

    @NotBlank(message = "成员学号不能为空")
    @Size(max = 32, message = "成员学号不能超过 32 个字符")
    private String studentNo;

    @NotBlank(message = "成员学院不能为空")
    @Size(max = 100, message = "成员学院不能超过 100 个字符")
    private String college;

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getStudentNo() {
        return studentNo;
    }

    public void setStudentNo(String studentNo) {
        this.studentNo = studentNo;
    }

    public String getCollege() {
        return college;
    }

    public void setCollege(String college) {
        this.college = college;
    }
}

