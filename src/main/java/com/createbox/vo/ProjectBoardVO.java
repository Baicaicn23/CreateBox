package com.createbox.vo;

import java.util.List;

/**
 * 进度看板数据，按四个项目状态分列。
 */
public class ProjectBoardVO {

    private final List<BoardColumnVO> columns;

    public ProjectBoardVO(List<BoardColumnVO> columns) {
        this.columns = columns;
    }

    public List<BoardColumnVO> getColumns() {
        return columns;
    }
}

