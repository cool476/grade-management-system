package com.grade.service;

import com.grade.common.BusinessException;
import com.grade.entity.Student;
import com.grade.entity.User;
import com.grade.mapper.ScoreMapper;
import com.grade.mapper.StudentMapper;
import com.grade.mapper.UserMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 学生管理服务：新增学生时同步创建登录账号。
 */
@Service
public class StudentService {

    private final StudentMapper studentMapper;
    private final UserMapper userMapper;
    private final ScoreMapper scoreMapper;

    public StudentService(StudentMapper studentMapper, UserMapper userMapper, ScoreMapper scoreMapper) {
        this.studentMapper = studentMapper;
        this.userMapper = userMapper;
        this.scoreMapper = scoreMapper;
    }

    public List<Student> list(Long majorId, Long classId, String keyword) {
        return studentMapper.list(majorId, classId, keyword);
    }

    @Transactional
    public void add(Student student) {
        if (student.getStudentNo() == null || student.getStudentNo().isEmpty()) {
            throw new BusinessException("学号不能为空");
        }
        if (student.getRealName() == null || student.getRealName().isEmpty()) {
            throw new BusinessException("学生姓名不能为空");
        }
        String username = student.getStudentNo();
        if (userMapper.findByUsername(username) != null) {
            throw new BusinessException("学号对应的登录账号已存在");
        }
        User user = new User();
        user.setUsername(username);
        user.setPassword("123456");
        user.setRealName(student.getRealName());
        user.setRole("STUDENT");
        user.setGender(student.getGender() == null ? "男" : student.getGender());
        user.setEmail(student.getEmail());
        user.setPhone(student.getPhone());
        user.setStatus(1);
        userMapper.insert(user);
        User saved = userMapper.findByUsername(username);
        student.setUserId(saved.getId());
        studentMapper.insert(student);
    }

    public void update(Student student) {
        if (student.getId() == null) {
            throw new BusinessException("学生ID不能为空");
        }
        studentMapper.update(student);
        // 同步登录账号档案（姓名、性别、邮箱、电话）
        User user = userMapper.findById(student.getUserId());
        if (user != null) {
            user.setRealName(student.getRealName());
            user.setGender(student.getGender());
            user.setEmail(student.getEmail());
            user.setPhone(student.getPhone());
            userMapper.update(user);
        }
    }

    @Transactional
    public void delete(Long id) {
        Student student = studentMapper.findById(id);
        if (student == null) {
            throw new BusinessException("学生不存在");
        }
        scoreMapper.listByStudentId(id).forEach(s -> scoreMapper.deleteById(s.getId()));
        studentMapper.deleteById(id);
        userMapper.deleteById(student.getUserId());
    }
}
