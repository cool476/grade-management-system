package com.grade.mapper;

import com.grade.entity.Teacher;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 教师数据访问，联表用户表取姓名与联系方式。
 */
@Repository
public class TeacherMapper {

    private final JdbcTemplate jdbc;

    public TeacherMapper(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    private static final String SELECT =
            "SELECT t.*, u.real_name AS real_name, u.email, u.phone " +
            "FROM teacher t LEFT JOIN sys_user u ON t.user_id = u.id ";

    public List<Teacher> list(String keyword) {
        String sql = SELECT + " WHERE 1=1";
        if (keyword != null && !keyword.isEmpty()) {
            sql += " AND (t.teacher_no LIKE ? OR u.real_name LIKE ?)";
            return jdbc.query(sql, (rs, i) -> map(rs), "%" + keyword + "%", "%" + keyword + "%");
        }
        return jdbc.query(sql, (rs, i) -> map(rs));
    }

    public Teacher findById(Long id) {
        List<Teacher> list = jdbc.query(SELECT + " WHERE t.id=?", (rs, i) -> map(rs), id);
        return list.isEmpty() ? null : list.get(0);
    }

    public Teacher findByUserId(Long userId) {
        List<Teacher> list = jdbc.query(SELECT + " WHERE t.user_id=?", (rs, i) -> map(rs), userId);
        return list.isEmpty() ? null : list.get(0);
    }

    public void insert(Teacher t) {
        jdbc.update("INSERT INTO teacher (user_id, teacher_no, title, department) VALUES (?, ?, ?, ?)",
                t.getUserId(), t.getTeacherNo(), t.getTitle(), t.getDepartment());
    }

    public void update(Teacher t) {
        jdbc.update("UPDATE teacher SET teacher_no=?, title=?, department=? WHERE id=?",
                t.getTeacherNo(), t.getTitle(), t.getDepartment(), t.getId());
    }

    private Teacher map(java.sql.ResultSet rs) throws java.sql.SQLException {
        Teacher t = new Teacher();
        t.setId(rs.getLong("id"));
        t.setUserId(rs.getLong("user_id"));
        t.setTeacherNo(rs.getString("teacher_no"));
        t.setTitle(rs.getString("title"));
        t.setDepartment(rs.getString("department"));
        t.setRealName(rs.getString("real_name"));
        t.setEmail(rs.getString("email"));
        t.setPhone(rs.getString("phone"));
        return t;
    }
}
