package com.grade.service;

import com.grade.common.BusinessException;
import com.grade.entity.User;
import com.grade.mapper.UserMapper;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 系统用户管理服务（管理员视角）。
 */
@Service
public class UserService {

    private final UserMapper userMapper;

    public UserService(UserMapper userMapper) {
        this.userMapper = userMapper;
    }

    public List<User> list(String role, String keyword) {
        return userMapper.list(role, keyword);
    }

    public void add(User user) {
        if (user.getUsername() == null || user.getUsername().isEmpty()) {
            throw new BusinessException("登录账号不能为空");
        }
        if (userMapper.findByUsername(user.getUsername()) != null) {
            throw new BusinessException("登录账号已存在");
        }
        if (user.getPassword() == null || user.getPassword().isEmpty()) {
            user.setPassword("123456");
        }
        if (user.getStatus() == null) {
            user.setStatus(1);
        }
        userMapper.insert(user);
    }

    public void update(User user) {
        if (user.getId() == null) {
            throw new BusinessException("用户ID不能为空");
        }
        userMapper.update(user);
    }

    public void delete(Long id) {
        userMapper.deleteById(id);
    }
}
