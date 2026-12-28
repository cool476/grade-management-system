-- =============================================================
-- 大学成绩管理系统 数据库建表脚本 (MySQL 8.0 / utf8mb4)
-- 说明：本脚本包含全部数据表结构、主外键约束与索引
-- =============================================================

DROP DATABASE IF EXISTS grade_system;
CREATE DATABASE grade_system DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE grade_system;

-- -------------------------------------------------------------
-- 1. 用户表（管理员 / 教师 / 学生 统一登录账号）
-- -------------------------------------------------------------
CREATE TABLE sys_user (
    id          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '用户ID',
    username    VARCHAR(50)  NOT NULL COMMENT '登录账号',
    password    VARCHAR(100) NOT NULL COMMENT '登录密码（演示环境明文，生产环境应加密存储）',
    real_name   VARCHAR(50)  NOT NULL COMMENT '真实姓名',
    role        VARCHAR(20)  NOT NULL COMMENT '角色：ADMIN-管理员 / TEACHER-教师 / STUDENT-学生',
    gender      VARCHAR(10)  DEFAULT '男' COMMENT '性别',
    email       VARCHAR(100) DEFAULT NULL COMMENT '邮箱',
    phone       VARCHAR(20)  DEFAULT NULL COMMENT '联系电话',
    status      TINYINT      NOT NULL DEFAULT 1 COMMENT '状态：1-启用 0-禁用',
    created_at  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_username (username)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '用户表';

-- -------------------------------------------------------------
-- 2. 专业表
-- -------------------------------------------------------------
CREATE TABLE major (
    id          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '专业ID',
    major_code  VARCHAR(20)  NOT NULL COMMENT '专业代码',
    major_name  VARCHAR(50)  NOT NULL COMMENT '专业名称',
    college     VARCHAR(50)  NOT NULL COMMENT '所属学院',
    description VARCHAR(200) DEFAULT NULL COMMENT '专业简介',
    PRIMARY KEY (id),
    UNIQUE KEY uk_major_code (major_code)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '专业表';

-- -------------------------------------------------------------
-- 3. 班级表
-- -------------------------------------------------------------
CREATE TABLE clazz (
    id              BIGINT      NOT NULL AUTO_INCREMENT COMMENT '班级ID',
    class_name      VARCHAR(50) NOT NULL COMMENT '班级名称',
    grade           INT         NOT NULL COMMENT '入学年级',
    major_id        BIGINT      NOT NULL COMMENT '所属专业ID',
    head_teacher_id BIGINT      DEFAULT NULL COMMENT '班主任（教师）ID',
    created_at      DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (id),
    KEY idx_clazz_major (major_id),
    CONSTRAINT fk_clazz_major FOREIGN KEY (major_id) REFERENCES major (id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '班级表';

-- -------------------------------------------------------------
-- 4. 教师表
-- -------------------------------------------------------------
CREATE TABLE teacher (
    id          BIGINT      NOT NULL AUTO_INCREMENT COMMENT '教师ID',
    user_id     BIGINT      NOT NULL COMMENT '关联用户ID',
    teacher_no  VARCHAR(20) NOT NULL COMMENT '工号',
    title       VARCHAR(20) DEFAULT '讲师' COMMENT '职称：教授/副教授/讲师/助教',
    department  VARCHAR(50) DEFAULT NULL COMMENT '所属院系',
    PRIMARY KEY (id),
    UNIQUE KEY uk_teacher_user (user_id),
    UNIQUE KEY uk_teacher_no (teacher_no),
    CONSTRAINT fk_teacher_user FOREIGN KEY (user_id) REFERENCES sys_user (id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '教师表';

-- -------------------------------------------------------------
-- 5. 学生表
-- -------------------------------------------------------------
CREATE TABLE student (
    id              BIGINT      NOT NULL AUTO_INCREMENT COMMENT '学生ID',
    user_id         BIGINT      NOT NULL COMMENT '关联用户ID',
    student_no      VARCHAR(20) NOT NULL COMMENT '学号',
    major_id        BIGINT      NOT NULL COMMENT '所属专业ID',
    class_id        BIGINT      NOT NULL COMMENT '所属班级ID',
    enrollment_year INT         NOT NULL COMMENT '入学年份',
    PRIMARY KEY (id),
    UNIQUE KEY uk_student_user (user_id),
    UNIQUE KEY uk_student_no (student_no),
    KEY idx_student_major (major_id),
    KEY idx_student_class (class_id),
    CONSTRAINT fk_student_user  FOREIGN KEY (user_id)  REFERENCES sys_user (id),
    CONSTRAINT fk_student_major FOREIGN KEY (major_id) REFERENCES major (id),
    CONSTRAINT fk_student_class FOREIGN KEY (class_id)  REFERENCES clazz (id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '学生表';

-- -------------------------------------------------------------
-- 6. 课程表
-- -------------------------------------------------------------
CREATE TABLE course (
    id          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '课程ID',
    course_code VARCHAR(20)  NOT NULL COMMENT '课程代码',
    course_name VARCHAR(50)  NOT NULL COMMENT '课程名称',
    credit      DECIMAL(3,1) NOT NULL COMMENT '学分',
    hours       INT          NOT NULL COMMENT '学时',
    course_type VARCHAR(10)  NOT NULL COMMENT '课程类型：必修/选修',
    semester    VARCHAR(20)  NOT NULL COMMENT '开课学期，如 2025-2026-1',
    teacher_id  BIGINT       NOT NULL COMMENT '授课教师ID',
    major_id    BIGINT       NOT NULL COMMENT '适用专业ID',
    description VARCHAR(200) DEFAULT NULL COMMENT '课程简介',
    PRIMARY KEY (id),
    UNIQUE KEY uk_course_code (course_code),
    KEY idx_course_teacher (teacher_id),
    KEY idx_course_major (major_id),
    CONSTRAINT fk_course_teacher FOREIGN KEY (teacher_id) REFERENCES teacher (id),
    CONSTRAINT fk_course_major   FOREIGN KEY (major_id)   REFERENCES major (id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '课程表';

-- -------------------------------------------------------------
-- 7. 成绩表（学生 × 课程 一条记录）
-- -------------------------------------------------------------
CREATE TABLE score (
    id          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '成绩ID',
    student_id  BIGINT       NOT NULL COMMENT '学生ID',
    course_id   BIGINT       NOT NULL COMMENT '课程ID',
    usual_score DECIMAL(5,1)  DEFAULT NULL COMMENT '平时成绩（百分制）',
    final_score DECIMAL(5,1)  DEFAULT NULL COMMENT '期末成绩（百分制）',
    total_score DECIMAL(5,1)  DEFAULT NULL COMMENT '总评成绩（平时40%+期末60%）',
    grade_point DECIMAL(3,2)  DEFAULT NULL COMMENT '绩点',
    semester    VARCHAR(20)  NOT NULL COMMENT '学期',
    create_time DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '录入时间',
    update_time DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_student_course (student_id, course_id),
    KEY idx_score_course (course_id),
    CONSTRAINT fk_score_student FOREIGN KEY (student_id) REFERENCES student (id),
    CONSTRAINT fk_score_course  FOREIGN KEY (course_id)  REFERENCES course (id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '成绩表';
