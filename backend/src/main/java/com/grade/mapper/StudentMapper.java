package com.grade.mapper;

import com.grade.entity.Student;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;

/**
 * 学生数据访问，联表专业、班级、用户表。
 */
@Repository
public class StudentMapper {

    private final JdbcTemplate jdbc;

    public StudentMapper(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    private static final String SELECT =
            "SELECT s.*, u.real_name AS real_name, u.gender, u.email, u.phone, " +
            "m.major_name AS major_name, c.class_name AS class_name " +
            "FROM student s " +
            "LEFT JOIN sys_user u ON s.user_id = u.id " +
            "LEFT JOIN major m ON s.major_id = m.id " +
            "LEFT JOIN clazz c ON s.class_id = c.id ";

    public List<Student> list(Long majorId, Long classId, String keyword) {
        StringBuilder sql = new StringBuilder(SELECT + " WHERE 1=1");
        List<Object> args = new ArrayList<>();
        if (majorId != null) {
            sql.append(" AND s.major_id = ?");
            args.add(majorId);
        }
        if (classId != null) {
            sql.append(" AND s.class_id = ?");
            args.add(classId);
        }
        if (keyword != null && !keyword.isEmpty()) {
            sql.append(" AND (s.student_no LIKE ? OR u.real_name LIKE ?)");
            args.add("%" + keyword + "%");
            args.add("%" + keyword + "%");
        }
        return jdbc.query(sql.toString(), (rs, i) -> map(rs), args.toArray());
    }

    public Student findById(Long id) {
        List<Student> list = jdbc.query(SELECT + " WHERE s.id=?", (rs, i) -> map(rs), id);
        return list.isEmpty() ? null : list.get(0);
    }

    public Student findByUserId(Long userId) {
        List<Student> list = jdbc.query(SELECT + " WHERE s.user_id=?", (rs, i) -> map(rs), userId);
        return list.isEmpty() ? null : list.get(0);
    }

    public void insert(Student s) {
        jdbc.update("INSERT INTO student (user_id, student_no, major_id, class_id, enrollment_year) VALUES (?, ?, ?, ?, ?)",
                s.getUserId(), s.getStudentNo(), s.getMajorId(), s.getClassId(), s.getEnrollmentYear());
    }

    public void update(Student s) {
        jdbc.update("UPDATE student SET student_no=?, major_id=?, class_id=?, enrollment_year=? WHERE id=?",
                s.getStudentNo(), s.getMajorId(), s.getClassId(), s.getEnrollmentYear(), s.getId());
    }

    public void deleteById(Long id) {
        jdbc.update("DELETE FROM student WHERE id=?", id);
    }

    private Student map(java.sql.ResultSet rs) throws java.sql.SQLException {
        Student s = new Student();
        s.setId(rs.getLong("id"));
        s.setUserId(rs.getLong("user_id"));
        s.setStudentNo(rs.getString("student_no"));
        s.setMajorId(rs.getLong("major_id"));
        s.setClassId(rs.getLong("class_id"));
        s.setEnrollmentYear(rs.getInt("enrollment_year"));
        s.setRealName(rs.getString("real_name"));
        s.setGender(rs.getString("gender"));
        s.setEmail(rs.getString("email"));
        s.setPhone(rs.getString("phone"));
        s.setMajorName(rs.getString("major_name"));
        s.setClassName(rs.getString("class_name"));
        return s;
    }
}
