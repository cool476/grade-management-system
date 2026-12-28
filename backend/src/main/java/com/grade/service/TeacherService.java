package com.grade.service;

import com.grade.common.BusinessException;
import com.grade.entity.Teacher;
import com.grade.entity.User;
import com.grade.mapper.TeacherMapper;
import com.grade.mapper.UserMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 教师管理服务：新增教师时同步创建登录账号。
 */
@Service
public class TeacherService {

    private final TeacherMapper teacherMapper;
    private final UserMapper userMapper;

    public TeacherService(TeacherMapper teacherMapper, UserMapper userMapper) {
        this.teacherMapper = teacherMapper;
        this.userMapper = userMapper;
    }

    public List<Teacher> list(String keyword) {
        return teacherMapper.list(keyword);
    }

    @Transactional
    public void add(Teacher teacher) {
        if (teacher.getTeacherNo() == null || teacher.getTeacherNo().isEmpty()) {
            throw new BusinessException("工号不能为空");
        }
        if (teacher.getRealName() == null || teacher.getRealName().isEmpty()) {
            throw new BusinessException("教师姓名不能为空");
        }
        if (userMapper.findByUsername(teacher.getTeacherNo()) != null) {
            throw new BusinessException("工号对应的登录账号已存在");
        }
        User user = new User();
        user.setUsername(teacher.getTeacherNo());
        user.setPassword("123456");
        user.setRealName(teacher.getRealName());
        user.setRole("TEACHER");
        user.setGender("男");
        user.setEmail(teacher.getEmail());
        user.setPhone(teacher.getPhone());
        user.setStatus(1);
        userMapper.insert(user);
        User saved = userMapper.findByUsername(teacher.getTeacherNo());
        teacher.setUserId(saved.getId());
        teacherMapper.insert(teacher);
    }

    public void update(Teacher teacher) {
        if (teacher.getId() == null) {
            throw new BusinessException("教师ID不能为空");
        }
        teacherMapper.update(teacher);
        // 同步登录账号档案（姓名、邮箱、电话）
        User user = userMapper.findById(teacher.getUserId());
        if (user != null) {
            user.setRealName(teacher.getRealName());
            user.setEmail(teacher.getEmail());
            user.setPhone(teacher.getPhone());
            userMapper.update(user);
        }
    }
}
