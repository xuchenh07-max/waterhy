package com.water.service.impl;

import com.water.exception.CustomException;
import com.water.mapper.SchoolMapper;
import com.water.pojo.School;
import com.water.service.SchoolService;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;

/**
 * @Author Alin
 * @date 2026/02/27
 * @Description:
 */
@Service
public class SchoolServiceImpl implements SchoolService {

    @Resource
    private SchoolMapper schoolMapper;

    @Override
    public List<School> findAll() {
        // 通用Mapper方法：查询所有
        return schoolMapper.selectAll();
    }

    @Override
    public void add(School school) {
        // 1. 非空校验
        if (school.getName() == null || "".equals(school.getName())) {
            throw new CustomException("学校名称不能为空");
        }
        // 2. 重复性判断
        School existSchool = schoolMapper.findByName(school.getName());
        if (existSchool != null) {
            throw new CustomException("该学校已存在，请勿重复添加");
        }
        // 保存非空属性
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
}