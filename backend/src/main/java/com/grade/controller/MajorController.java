package com.grade.controller;

import com.grade.common.Result;
import com.grade.entity.Major;
import com.grade.service.MajorService;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 专业管理接口。
 */
@RestController
@RequestMapping("/api/majors")
public class MajorController {

    private final MajorService majorService;

    public MajorController(MajorService majorService) {
        this.majorService = majorService;
    }

    @GetMapping
    public Result<List<Major>> list() {
        return Result.success(majorService.list());
    }

    @PostMapping
    public Result<Void> add(@RequestBody Major major) {
        majorService.add(major);
        return Result.success();
    }

    @PutMapping
    public Result<Void> update(@RequestBody Major major) {
        majorService.update(major);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        majorService.delete(id);
        return Result.success();
    }
}
