package com.grade.service;

import com.grade.common.BusinessException;
import com.grade.entity.Score;
import com.grade.mapper.CourseMapper;
import com.grade.mapper.ScoreMapper;
import com.grade.mapper.StudentMapper;
import com.grade.mapper.TeacherMapper;
import com.grade.mapper.UserMapper;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 成绩业务服务：成绩计算、学生总览、课程统计与平台概览。
 */
@Service
public class ScoreService {

    private final ScoreMapper scoreMapper;
    private final StudentMapper studentMapper;
    private final CourseMapper courseMapper;
    private final TeacherMapper teacherMapper;
    private final UserMapper userMapper;

    public ScoreService(ScoreMapper scoreMapper, StudentMapper studentMapper,
                        CourseMapper courseMapper, TeacherMapper teacherMapper, UserMapper userMapper) {
        this.scoreMapper = scoreMapper;
        this.studentMapper = studentMapper;
        this.courseMapper = courseMapper;
        this.teacherMapper = teacherMapper;
        this.userMapper = userMapper;
    }

    /** 管理视角：按条件查询全部成绩。 */
    public List<Score> listAll(Long studentId, Long courseId, String keyword) {
        return scoreMapper.listAll(studentId, courseId, keyword);
    }

    /** 教师视角：某门课程的成绩名单。 */
    public List<Score> courseScores(Long courseId) {
        return scoreMapper.listByCourseId(courseId);
    }

    /**
     * 录入或保存成绩：后端按 平时40% + 期末60% 计算总评与绩点。
     */
    public void saveScore(Score score) {
        if (score.getStudentId() == null || score.getCourseId() == null) {
            throw new BusinessException("学生与课程不能为空");
        }
        BigDecimal usual = score.getUsualScore();
        BigDecimal finalScore = score.getFinalScore();
        if (usual == null || finalScore == null) {
            throw new BusinessException("平时成绩与期末成绩不能为空");
        }
        if (usual.compareTo(BigDecimal.ZERO) < 0 || usual.compareTo(new BigDecimal("100")) > 0
                || finalScore.compareTo(BigDecimal.ZERO) < 0 || finalScore.compareTo(new BigDecimal("100")) > 0) {
            throw new BusinessException("成绩须在 0~100 之间");
        }
        BigDecimal total = usual.multiply(new BigDecimal("0.4"))
                .add(finalScore.multiply(new BigDecimal("0.6")))
                .setScale(1, RoundingMode.HALF_UP);
        score.setTotalScore(total);
        score.setGradePoint(toGradePoint(total));
        if (score.getSemester() == null || score.getSemester().isEmpty()) {
            score.setSemester("2025-2026-1");
        }
        scoreMapper.upsert(score);
    }

    /** 学生视角：个人成绩明细与汇总信息。 */
    public Map<String, Object> studentOverview(Long studentId) {
        List<Score> scores = scoreMapper.listByStudentId(studentId);
        Map<String, Object> result = new HashMap<>();
        result.put("list", scores);

        BigDecimal totalCredit = BigDecimal.ZERO;
        BigDecimal weightedScore = BigDecimal.ZERO;
        BigDecimal weightedGp = BigDecimal.ZERO;
        int failCount = 0;
        BigDecimal max = null;
        BigDecimal min = null;

        for (Score s : scores) {
            BigDecimal credit = s.getCredit() == null ? BigDecimal.ONE : s.getCredit();
            totalCredit = totalCredit.add(credit);
            weightedScore = weightedScore.add(s.getTotalScore().multiply(credit));
            weightedGp = weightedGp.add(s.getGradePoint().multiply(credit));
            if (s.getTotalScore().compareTo(new BigDecimal("60")) < 0) {
                failCount++;
            }
            if (max == null || s.getTotalScore().compareTo(max) > 0) max = s.getTotalScore();
            if (min == null || s.getTotalScore().compareTo(min) < 0) min = s.getTotalScore();
        }

        BigDecimal avg = totalCredit.compareTo(BigDecimal.ZERO) == 0 ? BigDecimal.ZERO
                : weightedScore.divide(totalCredit, 2, RoundingMode.HALF_UP);
        BigDecimal gpa = totalCredit.compareTo(BigDecimal.ZERO) == 0 ? BigDecimal.ZERO
                : weightedGp.divide(totalCredit, 2, RoundingMode.HALF_UP);

        result.put("totalCredit", totalCredit);
        result.put("averageScore", avg);
        result.put("gpa", gpa);
        result.put("failCount", failCount);
        result.put("maxScore", max);
        result.put("minScore", min);
        result.put("courseCount", scores.size());
        return result;
    }

    /** 平台概览统计（管理员仪表盘）。 */
    public Map<String, Object> dashboard() {
        List<Score> all = scoreMapper.listAll(null, null, null);
        long studentCount = studentMapper.list(null, null, null).size();
        long teacherCount = teacherMapper.list(null).size();
        long courseCount = courseMapper.list(null, null, null).size();

        BigDecimal sum = BigDecimal.ZERO;
        long pass = 0;
        for (Score s : all) {
            sum = sum.add(s.getTotalScore());
            if (s.getTotalScore().compareTo(new BigDecimal("60")) >= 0) pass++;
        }
        BigDecimal avg = all.isEmpty() ? BigDecimal.ZERO
                : sum.divide(BigDecimal.valueOf(all.size()), 2, RoundingMode.HALF_UP);
        BigDecimal passRate = all.isEmpty() ? BigDecimal.ZERO
                : BigDecimal.valueOf(pass)
                .multiply(new BigDecimal("100"))
                .divide(BigDecimal.valueOf(all.size()), 1, RoundingMode.HALF_UP);

        Map<String, Object> result = new HashMap<>();
        result.put("studentCount", studentCount);
        result.put("teacherCount", teacherCount);
        result.put("courseCount", courseCount);
        result.put("scoreCount", all.size());
        result.put("averageScore", avg);
        result.put("passRate", passRate);
        return result;
    }

    /** 总评成绩换算五级绩点。 */
    private BigDecimal toGradePoint(BigDecimal total) {
        if (total.compareTo(new BigDecimal("90")) >= 0) return new BigDecimal("4.0");
        if (total.compareTo(new BigDecimal("80")) >= 0) return new BigDecimal("3.0");
        if (total.compareTo(new BigDecimal("70")) >= 0) return new BigDecimal("2.0");
        if (total.compareTo(new BigDecimal("60")) >= 0) return new BigDecimal("1.0");
        return BigDecimal.ZERO;
    }
}
