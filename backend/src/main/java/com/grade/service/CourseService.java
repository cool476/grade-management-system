package com.grade.service;

import com.grade.common.BusinessException;
import com.grade.entity.Course;
import com.grade.mapper.CourseMapper;
import com.grade.mapper.ScoreMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 课程管理服务。
 */
@Service
public class CourseService {

    private final CourseMapper courseMapper;
    private final ScoreMapper scoreMapper;

    public CourseService(CourseMapper courseMapper, ScoreMapper scoreMapper) {
        this.courseMapper = courseMapper;
        this.scoreMapper = scoreMapper;
    }

    public List<Course> list(Long teacherId, Long majorId, String keyword) {
        return courseMapper.list(teacherId, majorId, keyword);
    }

    public Course detail(Long id) {
        Course course = courseMapper.findById(id);
        if (course == null) {
            throw new BusinessException("课程不存在");
        }
        return course;
    }

    public void add(Course course) {
        if (course.getCourseName() == null || course.getCourseName().isEmpty()) {
            throw new BusinessException("课程名称不能为空");
        }
        if (course.getTeacherId() == null || course.getMajorId() == null) {
            throw new BusinessException("请选择授课教师与适用专业");
        }
        courseMapper.insert(course);
    }

    public void update(Course course) {
        if (course.getId() == null) {
            throw new BusinessException("课程ID不能为空");
        }
        courseMapper.update(course);
    }

    @Transactional
    public void delete(Long id) {
        scoreMapper.listByCourseId(id).forEach(s -> scoreMapper.deleteById(s.getId()));
        courseMapper.deleteById(id);
    }
}
