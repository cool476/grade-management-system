package com.grade.service;

import com.grade.common.BusinessException;
import com.grade.entity.Major;
import com.grade.mapper.MajorMapper;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 专业管理服务。
 */
@Service
public class MajorService {

    private final MajorMapper majorMapper;

    public MajorService(MajorMapper majorMapper) {
        this.majorMapper = majorMapper;
    }

    public List<Major> list() {
        return majorMapper.list();
    }

    public void add(Major major) {
        if (major.getMajorName() == null || major.getMajorName().isEmpty()) {
            throw new BusinessException("专业名称不能为空");
        }
        majorMapper.insert(major);
    }

    public void update(Major major) {
        if (major.getId() == null) {
            throw new BusinessException("专业ID不能为空");
        }
        majorMapper.update(major);
    }

    public void delete(Long id) {
        majorMapper.deleteById(id);
    }
}
