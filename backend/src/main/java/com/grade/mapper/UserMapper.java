package com.grade.mapper;

import com.grade.entity.User;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 用户数据访问。
 */
@Repository
public class UserMapper {

    private final JdbcTemplate jdbc;
    private final BeanPropertyRowMapper<User> rowMapper = new BeanPropertyRowMapper<>(User.class);

    public UserMapper(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public User findByUsername(String username) {
        List<User> list = jdbc.query("SELECT * FROM sys_user WHERE username = ?", rowMapper, username);
        return list.isEmpty() ? null : list.get(0);
    }

    public User findById(Long id) {
        List<User> list = jdbc.query("SELECT * FROM sys_user WHERE id = ?", rowMapper, id);
        return list.isEmpty() ? null : list.get(0);
    }

    public List<User> list(String role, String keyword) {
        String sql = "SELECT * FROM sys_user WHERE 1=1";
        return jdbc.query(buildSql(sql, role, keyword), rowMapper, args(role, keyword));
    }

    public void insert(User u) {
        jdbc.update("INSERT INTO sys_user (username, password, real_name, role, gender, email, phone, status) " +
                        "VALUES (?, ?, ?, ?, ?, ?, ?, ?)",
                u.getUsername(), u.getPassword(), u.getRealName(), u.getRole(),
                u.getGender(), u.getEmail(), u.getPhone(), u.getStatus());
    }

    public void update(User u) {
        jdbc.update("UPDATE sys_user SET real_name=?, gender=?, email=?, phone=?, status=? WHERE id=?",
                u.getRealName(), u.getGender(), u.getEmail(), u.getPhone(), u.getStatus(), u.getId());
    }

    public void deleteById(Long id) {
        jdbc.update("DELETE FROM sys_user WHERE id=?", id);
    }

    private String buildSql(String base, String role, String keyword) {
        StringBuilder sql = new StringBuilder(base);
        if (role != null && !role.isEmpty()) {
            sql.append(" AND role = ?");
        }
        if (keyword != null && !keyword.isEmpty()) {
            sql.append(" AND (username LIKE ? OR real_name LIKE ?)");
        }
        return sql.toString();
    }

    private Object[] args(String role, String keyword) {
        java.util.List<Object> args = new java.util.ArrayList<>();
        if (role != null && !role.isEmpty()) {
            args.add(role);
        }
        if (keyword != null && !keyword.isEmpty()) {
            args.add("%" + keyword + "%");
            args.add("%" + keyword + "%");
        }
        return args.toArray();
    }
}
