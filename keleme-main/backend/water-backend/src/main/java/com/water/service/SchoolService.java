package com.water.service;

import com.water.pojo.School;
import java.util.List;

/**
 * @Author Alin
 * @date 2026/02/27
 */
public interface SchoolService {
    List<School> findAll();
    void add(School school);
    void update(School school);
    void delete(Integer id);
    School findById(Integer id);
}