package com.grade.controller;

import com.grade.common.AuthContext;
import com.grade.common.BusinessException;
import com.grade.common.Result;
import com.grade.entity.Course;
import com.grade.entity.Score;
import com.grade.service.AuthService;
import com.grade.service.CourseService;
import com.grade.service.ScoreService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

/**
 * 成绩接口：管理视角、教师视角、学生视角。
 */
@RestController
@RequestMapping("/api")
public class ScoreController {

    private final ScoreService scoreService;
    private final CourseService courseService;
    private final AuthService authService;

    public ScoreController(ScoreService scoreService, CourseService courseService, AuthService authService) {
        this.scoreService = scoreService;
        this.courseService = courseService;
        this.authService = authService;
    }

    /** 管理员：全部成绩查询。 */
    @GetMapping("/scores")
    public Result<List<Score>> list(@RequestParam(required = false) Long studentId,
                                    @RequestParam(required = false) Long courseId,
                                    @RequestParam(required = false) String keyword) {
        return Result.success(scoreService.listAll(studentId, courseId, keyword));
    }

    /** 管理员：平台概览统计。 */
    @GetMapping("/dashboard")
    public Result<Map<String, Object>> dashboard() {
        return Result.success(scoreService.dashboard());
    }

    /** 教师：本人授课课程。 */
    @GetMapping("/teacher/my-courses")
    public Result<List<Course>> myCourses() {
        Map<String, Object> profile = authService.profile(AuthContext.currentUserId());
        Long teacherId = profile.get("teacherId") == null ? null : Long.valueOf(profile.get("teacherId").toString());
        return Result.success(courseService.list(teacherId, null, null));
    }

    /** 教师：某门课程成绩名单。 */
    @GetMapping("/teacher/scores")
    public Result<List<Score>> teacherScores(@RequestParam Long courseId) {
        return Result.success(scoreService.courseScores(courseId));
    }

    /** 教师：录入或保存成绩。 */
    @PostMapping("/teacher/scores")
    public Result<Void> saveScore(@RequestBody Score score) {
        scoreService.saveScore(score);
        return Result.success();
    }

    /** 学生：个人成绩总览。 */
    @GetMapping("/student/overview")
    public Result<Map<String, Object>> studentOverview() {
        Map<String, Object> profile = authService.profile(AuthContext.currentUserId());
        Object studentId = profile.get("studentId");
        if (studentId == null) {
            throw new BusinessException("当前账号不是学生账号");
        }
        return Result.success(scoreService.studentOverview(Long.valueOf(studentId.toString())));
    }
}
