-- =====================================================================
-- 业务表（MySQL 语法）。Flowable 自身的 ACT_* 表由引擎按 database-schema-update 自动创建。
-- =====================================================================

CREATE TABLE IF NOT EXISTS sys_user (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    username    VARCHAR(64)  NOT NULL,
    password    VARCHAR(128) NOT NULL,
    real_name   VARCHAR(64),
    email       VARCHAR(128),
    phone       VARCHAR(32),
    dept_id     BIGINT,
    role_code   VARCHAR(32),
    status      TINYINT DEFAULT 1,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted     TINYINT DEFAULT 0,
    UNIQUE KEY uk_sys_user_username (username)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS sys_dept (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    name        VARCHAR(64) NOT NULL,
    code        VARCHAR(64) NOT NULL,
    sort        INT DEFAULT 0,
    remark      VARCHAR(255),
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted     TINYINT DEFAULT 0,
    UNIQUE KEY uk_sys_dept_code (code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS leave_apply (
    id                  BIGINT AUTO_INCREMENT PRIMARY KEY,
    process_instance_id VARCHAR(64),
    apply_user_id       VARCHAR(64),
    apply_user_name     VARCHAR(64),
    dept_id             BIGINT,
    dept_name           VARCHAR(64),
    leave_type          VARCHAR(32),
    days                DECIMAL(8, 2),
    reason              VARCHAR(500),
    status              TINYINT DEFAULT 0,
    create_time         DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time         DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted             TINYINT DEFAULT 0,
    KEY idx_leave_apply_pid (process_instance_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS wf_approve_record (
    id                  BIGINT AUTO_INCREMENT PRIMARY KEY,
    process_instance_id VARCHAR(64),
    task_id             VARCHAR(64),
    task_name           VARCHAR(128),
    activity_key        VARCHAR(64),
    assignee            VARCHAR(64),
    assignee_name       VARCHAR(64),
    result              VARCHAR(16),
    opinion             VARCHAR(500),
    create_time         DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time         DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted             TINYINT DEFAULT 0,
    KEY idx_approve_pid (process_instance_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
