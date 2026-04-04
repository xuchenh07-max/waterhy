package com.water.service.impl;

import com.github.pagehelper.PageInfo;
import com.water.exception.CustomException;
import com.water.mapper.SchoolMapper;
import com.water.pojo.Params;
import com.water.pojo.School;
import com.water.service.SchoolService;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;

/**
 * @Author Alin
 * @date 2026/02/27
 */
@Service
public class SchoolServiceImpl implements SchoolService {

    @Resource
    private SchoolMapper schoolMapper;

    @Override
    public PageInfo<School> findBySearch(Params params) {
        // 1. 开启分页 (严格对应你 StationsServiceImpl 的逻辑)
        com.github.pagehelper.PageHelper.startPage(params.getPageNum(), params.getPageSize());

        // 2. 调用 mapper 查询 (对应的 xml 你已经写好了)
        List<School> list = schoolMapper.findBySearch(params);

        // 3. 返回封装好的 PageInfo
        return new PageInfo<>(list);
    }

    @Override
    public List<School> findAll() {
        return schoolMapper.selectAll();
    }

    @Override
    public void add(School school) {
        if (school.getName() == null || "".equals(school.getName())) {
            throw new CustomException("学校名称不能为空");
        }
        // 注意：这里建议也校验一下 code 不能为空
        schoolMapper.insertSelective(school);
    }

    @Override
    public void update(School school) {
        schoolMapper.updateByPrimaryKeySelective(school);
    }

    @Override
    public void delete(Integer id) {
        schoolMapper.deleteByPrimaryKey(id);
    }

    @Override
    public School findById(Integer id) {
        return schoolMapper.selectByPrimaryKey(id);
    }

    @Override
    public List<School> findSchoolsByStationId(Integer stationId) {
        return schoolMapper.findSchoolsByStationId(stationId);
    }
}