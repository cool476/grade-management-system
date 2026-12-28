package com.grade.mapper;

import com.grade.entity.Clazz;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 班级数据访问，联表查询专业名称与班主任姓名。
 */
@Repository
public class ClazzMapper {

    private final JdbcTemplate jdbc;

    public ClazzMapper(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    private static final String SELECT =
            "SELECT c.*, m.major_name AS major_name, u.real_name AS head_teacher_name " +
            "FROM clazz c LEFT JOIN major m ON c.major_id = m.id " +
            "LEFT JOIN teacher t ON c.head_teacher_id = t.id " +
            "LEFT JOIN sys_user u ON t.user_id = u.id ";

    public List<Clazz> list(Long majorId) {
        String sql = SELECT + "WHERE 1=1";
        if (majorId != null) {
            sql += " AND c.major_id = ?";
            return jdbc.query(sql, (rs, i) -> map(rs), majorId);
        }
        return jdbc.query(sql, (rs, i) -> map(rs));
    }

    public Clazz findById(Long id) {
        List<Clazz> list = jdbc.query(SELECT + " WHERE c.id=?", (rs, i) -> map(rs), id);
        return list.isEmpty() ? null : list.get(0);
    }

    public void insert(Clazz c) {
        jdbc.update("INSERT INTO clazz (class_name, grade, major_id, head_teacher_id) VALUES (?, ?, ?, ?)",
                c.getClassName(), c.getGrade(), c.getMajorId(), c.getHeadTeacherId());
    }

    public void update(Clazz c) {
        jdbc.update("UPDATE clazz SET class_name=?, grade=?, major_id=?, head_teacher_id=? WHERE id=?",
                c.getClassName(), c.getGrade(), c.getMajorId(), c.getHeadTeacherId(), c.getId());
    }

    public void deleteById(Long id) {
        jdbc.update("DELETE FROM clazz WHERE id=?", id);
    }

    private Clazz map(java.sql.ResultSet rs) throws java.sql.SQLException {
        Clazz c = new Clazz();
        c.setId(rs.getLong("id"));
        c.setClassName(rs.getString("class_name"));
        c.setGrade(rs.getInt("grade"));
        c.setMajorId(rs.getLong("major_id"));
        c.setHeadTeacherId(rs.getLong("head_teacher_id"));
        c.setMajorName(rs.getString("major_name"));
        c.setHeadTeacherName(rs.getString("head_teacher_name"));
        return c;
    }
}
