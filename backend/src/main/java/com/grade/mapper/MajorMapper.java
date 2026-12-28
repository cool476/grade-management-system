package com.grade.mapper;

import com.grade.entity.Major;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 专业数据访问。
 */
@Repository
public class MajorMapper {

    private final JdbcTemplate jdbc;
    private final BeanPropertyRowMapper<Major> rowMapper = new BeanPropertyRowMapper<>(Major.class);

    public MajorMapper(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public List<Major> list() {
        return jdbc.query("SELECT * FROM major ORDER BY id", rowMapper);
    }

    public Major findById(Long id) {
        List<Major> list = jdbc.query("SELECT * FROM major WHERE id=?", rowMapper, id);
        return list.isEmpty() ? null : list.get(0);
    }

    public void insert(Major m) {
        jdbc.update("INSERT INTO major (major_code, major_name, college, description) VALUES (?, ?, ?, ?)",
                m.getMajorCode(), m.getMajorName(), m.getCollege(), m.getDescription());
    }

    public void update(Major m) {
        jdbc.update("UPDATE major SET major_code=?, major_name=?, college=?, description=? WHERE id=?",
                m.getMajorCode(), m.getMajorName(), m.getCollege(), m.getDescription(), m.getId());
    }

    public void deleteById(Long id) {
        jdbc.update("DELETE FROM major WHERE id=?", id);
    }
}
