package com.grade.service;

import com.grade.common.BusinessException;
import com.grade.entity.Clazz;
import com.grade.mapper.ClazzMapper;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 班级管理服务。
 */
@Service
public class ClazzService {

    private final ClazzMapper clazzMapper;

    public ClazzService(ClazzMapper clazzMapper) {
        this.clazzMapper = clazzMapper;
    }

    public List<Clazz> list(Long majorId) {
        return clazzMapper.list(majorId);
    }

    public void add(Clazz clazz) {
        if (clazz.getClassName() == null || clazz.getClassName().isEmpty()) {
            throw new BusinessException("班级名称不能为空");
        }
        if (clazz.getMajorId() == null) {
            throw new BusinessException("请选择所属专业");
        }
        clazzMapper.insert(clazz);
    }

    public void update(Clazz clazz) {
        if (clazz.getId() == null) {
            throw new BusinessException("班级ID不能为空");
        }
        clazzMapper.update(clazz);
    }

    public void delete(Long id) {
        clazzMapper.deleteById(id);
    }
}
