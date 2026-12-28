package com.grade.controller;

import com.grade.common.Result;
import com.grade.entity.Teacher;
import com.grade.service.TeacherService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 教师管理接口。
 */
@RestController
@RequestMapping("/api/teachers")
public class TeacherController {

    private final TeacherService teacherService;

    public TeacherController(TeacherService teacherService) {
        this.teacherService = teacherService;
    }

    @GetMapping
    public Result<List<Teacher>> list(@RequestParam(required = false) String keyword) {
        return Result.success(teacherService.list(keyword));
    }

    @PostMapping
    public Result<Void> add(@RequestBody Teacher teacher) {
        teacherService.add(teacher);
        return Result.success();
    }

    @PutMapping
    public Result<Void> update(@RequestBody Teacher teacher) {
        teacherService.update(teacher);
        return Result.success();
    }
}
