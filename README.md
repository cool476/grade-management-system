# 大学成绩管理系统（Spring Boot 4 + Vue 3）

面向高校教学场景的 Web 成绩管理系统，支持管理员、教师、学生三类角色，覆盖专业、班级、教师、学生、课程、成绩的全量业务流程。

## 一、技术栈

| 端 | 技术 |
| --- | --- |
| 后端 | Spring Boot 4.0、Spring MVC、Spring JDBC（JdbcTemplate）、MySQL 8.0、自研 HS256 JWT、Java 17 |
| 前端 | Vue 3.5、Vite 5、Element Plus 2.8、Pinia 2、Vue Router 4、Axios 1.7 |
| 部署 | Docker、docker-compose、Nginx（静态资源托管 + 接口反向代理） |

## 二、功能模块

- **管理员**：专业管理、班级管理、教师管理、学生管理、课程管理、成绩查询、平台概览统计（学生/教师/课程/成绩数量、平均分、及格率）。
- **教师**：查看本人授课课程，按课程录入/修改平时成绩、期末成绩，系统自动计算总评（平时 40% + 期末 60%）与五级绩点，并给出课程内排名。
- **学生**：查看个人成绩明细、已修学分、加权平均分、GPA、不及格门数、最高/最低分及课程排名。

## 三、目录结构

```
grade-system/
├── backend/                          # Spring Boot 后端
│   ├── Dockerfile
│   ├── pom.xml
│   └── src/main/
│       ├── java/com/grade/
│       │   ├── GradeApplication.java
│       │   ├── common/              # 统一响应、JWT、上下文、拦截器、业务异常
│       │   ├── config/               # Web 跨域、拦截器注册、全局异常处理
│       │   ├── controller/          # 表现层接口
│       │   ├── service/              # 业务层
│       │   ├── mapper/               # 持久层（JdbcTemplate）
│       │   ├── entity/              # 实体类
│       │   └── dto/                  # 登录请求/响应
│       └── resources/application.yml
├── frontend/                        # Vue 3 前端
│   ├── Dockerfile
│   ├── nginx.conf
│   ├── package.json
│   ├── vite.config.js
│   └── src/
│       ├── api/                     # 接口封装
│       ├── layout/                   # 主布局
│       ├── router/                   # 路由与角色守卫
│       ├── store/                    # Pinia 用户状态
│       ├── views/                    # 页面
│       └── main.js
├── sql/
│   ├── schema.sql                    # 建表脚本（含主外键、索引）
│   └── data.sql                      # 测试数据（3 专业 / 4 班级 / 5 教师 / 24 学生 / 8 课程 / 成绩记录）
├── docker-compose.yml
└── README.md
```

## 四、快速开始

### 方式一：Docker 一键部署（推荐）

前置环境：Docker 20+、docker-compose 插件。

```bash
# 在项目根目录执行
docker compose up -d --build
```

- 前端访问地址：http://localhost
- 后端接口地址：http://localhost:8080
- MySQL 容器：`grade-mysql`，库名 `grade_system`，root 密码 `root`，首次启动自动执行 `sql/schema.sql` 与 `sql/data.sql`。

### 方式二：本地开发运行

1. 启动 MySQL 8，手动执行 `sql/schema.sql`、`sql/data.sql` 建库灌数。
2. 启动后端（需 JDK 17、Maven 3.9+）：

```bash
cd backend
mvn spring-boot:run
```

3. 启动前端（需 Node 18+）：

```bash
cd frontend
npm install
npm run dev
```

前端开发端口 5173，已配置代理将 `/api` 转发到 `http://localhost:8080`。

## 五、默认演示账号

| 角色 | 账号 | 密码 |
| --- | --- | --- |
| 管理员 | admin | 123456 |
| 教师 | t001 | 123456 |
| 学生 | s001 | 123456 |

## 六、主要接口一览（前缀 `/api`）

| 方法 | 路径 | 说明 |
| --- | --- | --- |
| POST | `/auth/login` | 账号密码登录，返回 JWT |
| GET | `/auth/info` | 获取当前登录用户档案 |
| GET | `/majors` `/clazzes` `/teachers` `/students` `/courses` | 基础数据列表查询 |
| POST/PUT/DELETE | 同上路径 | 新增 / 编辑 / 删除 |
| GET | `/scores` | 管理员查询全部成绩（可按学生、课程、关键字过滤） |
| GET | `/dashboard` | 平台概览统计 |
| GET | `/teacher/my-courses` | 教师本人授课课程 |
| GET | `/teacher/scores?courseId=` | 教师某课程成绩名单 |
| POST | `/teacher/scores` | 教师录入/保存成绩 |
| GET | `/student/overview` | 学生个人成绩总览 |

## 七、交付说明

- 后端源码不含 `target/`，前端源码不含 `node_modules/`、`dist/`；
- 数据库建表语句与测试数据位于 `sql/` 目录；
- 设计报告见 `大学成绩管理系统-课程设计报告.docx`；
- AI 使用情况说明见 `AI使用说明.md`。
