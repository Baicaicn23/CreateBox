USE createbox;

-- 项目主表：保存项目基本信息和四个关键时间节点
CREATE TABLE IF NOT EXISTS project (
    id BIGINT NOT NULL AUTO_INCREMENT,
    name VARCHAR(100) NOT NULL,
    track VARCHAR(50) NOT NULL,
    team_name VARCHAR(100) NOT NULL,
    status VARCHAR(20) NOT NULL,
    start_date DATE NULL,
    midterm_date DATE NULL,
    finish_date DATE NULL,
    award_date DATE NULL,
    description TEXT NULL,
    deleted TINYINT NOT NULL DEFAULT 0,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    KEY idx_project_status_deleted (status, deleted),
    KEY idx_project_track_deleted (track, deleted),
    KEY idx_project_updated_at (updated_at),
    CONSTRAINT chk_project_status
        CHECK (status IN ('PENDING', 'IN_PROGRESS', 'COMPLETED', 'AWARDED'))
) ENGINE = InnoDB
  DEFAULT CHARACTER SET = utf8mb4
  COLLATE = utf8mb4_0900_ai_ci;

-- 项目成员表：一个项目对应多个成员
CREATE TABLE IF NOT EXISTS project_member (
    id BIGINT NOT NULL AUTO_INCREMENT,
    project_id BIGINT NOT NULL,
    name VARCHAR(50) NOT NULL,
    student_no VARCHAR(32) NOT NULL,
    college VARCHAR(100) NOT NULL,
    role VARCHAR(20) NOT NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_member_project_student (project_id, student_no),
    KEY idx_member_project_id (project_id),
    CONSTRAINT fk_member_project
        FOREIGN KEY (project_id) REFERENCES project (id) ON DELETE CASCADE,
    CONSTRAINT chk_member_role
        CHECK (role IN ('LEADER', 'CORE', 'MEMBER'))
) ENGINE = InnoDB
  DEFAULT CHARACTER SET = utf8mb4
  COLLATE = utf8mb4_0900_ai_ci;

-- 成果标签表：项目与固定成果类别之间的关联表
CREATE TABLE IF NOT EXISTS project_achievement (
    id BIGINT NOT NULL AUTO_INCREMENT,
    project_id BIGINT NOT NULL,
    type VARCHAR(30) NOT NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_achievement_project_type (project_id, type),
    KEY idx_achievement_project_id (project_id),
    CONSTRAINT fk_achievement_project
        FOREIGN KEY (project_id) REFERENCES project (id) ON DELETE CASCADE,
    CONSTRAINT chk_achievement_type
        CHECK (type IN ('SOFTWARE_COPYRIGHT', 'PATENT', 'COMPETITION_AWARD', 'PAPER', 'OPEN_SOURCE'))
) ENGINE = InnoDB
  DEFAULT CHARACTER SET = utf8mb4
  COLLATE = utf8mb4_0900_ai_ci;

