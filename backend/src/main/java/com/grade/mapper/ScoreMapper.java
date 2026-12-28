package com.grade.mapper;

import com.grade.entity.Score;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;

/**
 * 成绩数据访问，联表学生、班级、课程表，并计算课程内排名。
 */
@Repository
public class ScoreMapper {

    private final JdbcTemplate jdbc;

    public ScoreMapper(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    private static final String SELECT =
            "SELECT s.*, u.real_name AS student_name, st.student_no, c.class_name, " +
                    "co.course_name, co.course_code, co.credit, co.course_type, " +
                    "(SELECT COUNT(DISTINCT s2.total_score) + 1 FROM score s2 " +
                    " WHERE s2.course_id = s.course_id AND s2.total_score > s.total_score) AS rank " +
                    "FROM score s " +
                    "LEFT JOIN student st ON s.student_id = st.id " +
                    "LEFT JOIN sys_user u ON st.user_id = u.id " +
                    "LEFT JOIN clazz c ON st.class_id = c.id " +
                    "LEFT JOIN course co ON s.course_id = co.id ";


    public List<Score> listByStudentId(Long studentId) {
        return jdbc.query(SELECT + " WHERE s.student_id=? ORDER BY co.semester, co.id",
                (rs, i) -> map(rs), studentId);
    }

    public List<Score> listByCourseId(Long courseId) {
        return jdbc.query(SELECT + " WHERE s.course_id=? ORDER BY s.total_score DESC",
                (rs, i) -> map(rs), courseId);
    }

    public List<Score> listAll(Long studentId, Long courseId, String keyword) {
        StringBuilder sql = new StringBuilder(SELECT + " WHERE 1=1");
        List<Object> args = new ArrayList<>();
        if (studentId != null) {
            sql.append(" AND s.student_id = ?");
            args.add(studentId);
        }
        if (courseId != null) {
            sql.append(" AND s.course_id = ?");
            args.add(courseId);
        }
        if (keyword != null && !keyword.isEmpty()) {
            sql.append(" AND (u.real_name LIKE ? OR st.student_no LIKE ? OR co.course_name LIKE ?)");
            args.add("%" + keyword + "%");
            args.add("%" + keyword + "%");
            args.add("%" + keyword + "%");
        }
        return jdbc.query(sql.toString(), (rs, i) -> map(rs), args.toArray());
    }

    public Score findByStudentAndCourse(Long studentId, Long courseId) {
        List<Score> list = jdbc.query(SELECT + " WHERE s.student_id=? AND s.course_id=?",
                (rs, i) -> map(rs), studentId, courseId);
        return list.isEmpty() ? null : list.get(0);
    }

    /**
     * 存在则更新，不存在则插入。
     */
    public void upsert(Score s) {
        Score exist = findByStudentAndCourse(s.getStudentId(), s.getCourseId());
        if (exist == null) {
            jdbc.update("INSERT INTO score (student_id, course_id, usual_score, final_score, total_score, grade_point, semester) " +
                            "VALUES (?, ?, ?, ?, ?, ?, ?)",
                    s.getStudentId(), s.getCourseId(), s.getUsualScore(), s.getFinalScore(),
                    s.getTotalScore(), s.getGradePoint(), s.getSemester());
        } else {
            jdbc.update("UPDATE score SET usual_score=?, final_score=?, total_score=?, grade_point=?, semester=? WHERE id=?",
                    s.getUsualScore(), s.getFinalScore(), s.getTotalScore(), s.getGradePoint(), s.getSemester(), exist.getId());
        }
    }

    public void deleteById(Long id) {
        jdbc.update("DELETE FROM score WHERE id=?", id);
    }

    private Score map(java.sql.ResultSet rs) throws java.sql.SQLException {
        Score s = new Score();
        s.setId(rs.getLong("id"));
        s.setStudentId(rs.getLong("student_id"));
        s.setCourseId(rs.getLong("course_id"));
        s.setUsualScore(rs.getBigDecimal("usual_score"));
        s.setFinalScore(rs.getBigDecimal("final_score"));
        s.setTotalScore(rs.getBigDecimal("total_score"));
        s.setGradePoint(rs.getBigDecimal("grade_point"));
        s.setSemester(rs.getString("semester"));
        s.setStudentName(rs.getString("student_name"));
        s.setStudentNo(rs.getString("student_no"));
        s.setClassName(rs.getString("class_name"));
        s.setCourseName(rs.getString("course_name"));
        s.setCourseCode(rs.getString("course_code"));
        s.setCredit(rs.getBigDecimal("credit"));
        s.setCourseType(rs.getString("course_type"));
        s.setRank(rs.getInt("rank"));
        return s;
    }
}
