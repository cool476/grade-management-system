package com.grade.mapper;

import com.grade.entity.Course;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;

/**
 * 课程数据访问，联表教师、专业表。
 */
@Repository
public class CourseMapper {

    private final JdbcTemplate jdbc;

    public CourseMapper(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    private static final String SELECT =
            "SELECT co.*, u.real_name AS teacher_name, m.major_name AS major_name " +
            "FROM course co " +
            "LEFT JOIN teacher t ON co.teacher_id = t.id " +
            "LEFT JOIN sys_user u ON t.user_id = u.id " +
            "LEFT JOIN major m ON co.major_id = m.id ";

    public List<Course> list(Long teacherId, Long majorId, String keyword) {
        StringBuilder sql = new StringBuilder(SELECT + " WHERE 1=1");
        List<Object> args = new ArrayList<>();
        if (teacherId != null) {
            sql.append(" AND co.teacher_id = ?");
            args.add(teacherId);
        }
        if (majorId != null) {
            sql.append(" AND co.major_id = ?");
            args.add(majorId);
        }
        if (keyword != null && !keyword.isEmpty()) {
            sql.append(" AND (co.course_code LIKE ? OR co.course_name LIKE ?)");
            args.add("%" + keyword + "%");
            args.add("%" + keyword + "%");
        }
        return jdbc.query(sql.toString(), (rs, i) -> map(rs), args.toArray());
    }

    public Course findById(Long id) {
        List<Course> list = jdbc.query(SELECT + " WHERE co.id=?", (rs, i) -> map(rs), id);
        return list.isEmpty() ? null : list.get(0);
    }

    public void insert(Course c) {
        jdbc.update("INSERT INTO course (course_code, course_name, credit, hours, course_type, semester, teacher_id, major_id, description) " +
                        "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)",
                c.getCourseCode(), c.getCourseName(), c.getCredit(), c.getHours(), c.getCourseType(),
                c.getSemester(), c.getTeacherId(), c.getMajorId(), c.getDescription());
    }

    public void update(Course c) {
        jdbc.update("UPDATE course SET course_code=?, course_name=?, credit=?, hours=?, course_type=?, semester=?, " +
                        "teacher_id=?, major_id=?, description=? WHERE id=?",
                c.getCourseCode(), c.getCourseName(), c.getCredit(), c.getHours(), c.getCourseType(),
                c.getSemester(), c.getTeacherId(), c.getMajorId(), c.getDescription(), c.getId());
    }

    public void deleteById(Long id) {
        jdbc.update("DELETE FROM course WHERE id=?", id);
    }

    private Course map(java.sql.ResultSet rs) throws java.sql.SQLException {
        Course c = new Course();
        c.setId(rs.getLong("id"));
        c.setCourseCode(rs.getString("course_code"));
        c.setCourseName(rs.getString("course_name"));
        c.setCredit(rs.getBigDecimal("credit"));
        c.setHours(rs.getInt("hours"));
        c.setCourseType(rs.getString("course_type"));
        c.setSemester(rs.getString("semester"));
        c.setTeacherId(rs.getLong("teacher_id"));
        c.setMajorId(rs.getLong("major_id"));
        c.setDescription(rs.getString("description"));
        c.setTeacherName(rs.getString("teacher_name"));
        c.setMajorName(rs.getString("major_name"));
        return c;
    }
}
