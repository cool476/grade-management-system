package com.grade.service;

import com.grade.common.BusinessException;
import com.grade.common.JwtUtil;
import com.grade.dto.LoginResponse;
import com.grade.entity.Student;
import com.grade.entity.Teacher;
import com.grade.entity.User;
import com.grade.mapper.StudentMapper;
import com.grade.mapper.TeacherMapper;
import com.grade.mapper.UserMapper;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

/**
 * 认证与当前用户信息服务。
 */
@Service
public class AuthService {

    private final UserMapper userMapper;
    private final TeacherMapper teacherMapper;
    private final StudentMapper studentMapper;
    private final JwtUtil jwtUtil;

    public AuthService(UserMapper userMapper, TeacherMapper teacherMapper,
                       StudentMapper studentMapper, JwtUtil jwtUtil) {
        this.userMapper = userMapper;
        this.teacherMapper = teacherMapper;
        this.studentMapper = studentMapper;
        this.jwtUtil = jwtUtil;
    }

    /**
     * 账号密码登录，成功返回令牌与基本信息。
     */
    public LoginResponse login(String username, String password) {
        if (username == null || username.isEmpty() || password == null || password.isEmpty()) {
            throw new BusinessException("账号和密码不能为空");
        }
        User user = userMapper.findByUsername(username);
        if (user == null || !password.equals(user.getPassword())) {
            throw new BusinessException("账号或密码错误");
        }
        if (user.getStatus() != null && user.getStatus() == 0) {
            throw new BusinessException("账号已被禁用，请联系管理员");
        }
        String token = jwtUtil.createToken(user.getId(), user.getUsername(), user.getRole());
        return new LoginResponse(token, user.getId(), user.getUsername(), user.getRealName(), user.getRole());
    }

    /**
     * 获取当前登录用户的聚合信息（含教师/学生档案）。
     */
    public Map<String, Object> profile(Long userId) {
        User user = userMapper.findById(userId);
        if (user == null) {
            throw new BusinessException(401, "用户不存在");
        }
        Map<String, Object> result = new HashMap<>();
        result.put("userId", user.getId());
        result.put("username", user.getUsername());
        result.put("realName", user.getRealName());
        result.put("role", user.getRole());
        result.put("gender", user.getGender());
        result.put("email", user.getEmail());
        result.put("phone", user.getPhone());

        if ("TEACHER".equals(user.getRole())) {
            Teacher teacher = teacherMapper.findByUserId(userId);
            if (teacher != null) {
                result.put("teacherId", teacher.getId());
                result.put("teacherNo", teacher.getTeacherNo());
                result.put("title", teacher.getTitle());
                result.put("department", teacher.getDepartment());
            }
        } else if ("STUDENT".equals(user.getRole())) {
            Student student = studentMapper.findByUserId(userId);
            if (student != null) {
                result.put("studentId", student.getId());
                result.put("studentNo", student.getStudentNo());
                result.put("majorId", student.getMajorId());
                result.put("classId", student.getClassId());
                result.put("majorName", student.getMajorName());
                result.put("className", student.getClassName());
                result.put("enrollmentYear", student.getEnrollmentYear());
            }
        }
        return result;
    }
}
