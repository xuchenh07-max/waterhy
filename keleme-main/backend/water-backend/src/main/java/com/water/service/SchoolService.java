package com.water.service;

import com.github.pagehelper.PageInfo;
import com.water.pojo.Params;
import com.water.pojo.School;
import java.util.List;

public interface SchoolService {
    // 补上这个方法
    PageInfo<School> findBySearch(Params params);

    List<School> findAll();
    void add(School school);
    void update(School school);
    void delete(Integer id);
    School findById(Integer id);
}