package com.water.service;

import com.github.pagehelper.PageInfo;
import com.water.pojo.Params;
import com.water.pojo.School;

import java.util.List;

/**
 * 学校信息管理服务接口
 * 提供对学校信息的增删改查及分页查询功能
 */
public interface SchoolService {

    /**
     * 根据搜索参数分页查询学校信息
     * @param params 搜索参数
     * @return 分页后的学校信息
     */
    PageInfo<School> findBySearch(Params params);

    /**
     * 查询所有学校信息
     * @return 所有学校信息列表
     */
    List<School> findAll();

    /**
     * 添加新的学校信息
     * @param school 学校对象
     */
    void add(School school);

    /**
     * 更新学校信息
     * @param school 学校对象
     */
    void update(School school);

    /**
     * 删除学校信息
     * @param id 学校ID
     */
    void delete(Integer id);

    /**
     * 根据学校ID查询学校信息
     * @param id 学校ID
     * @return 学校对象
     */
    School findById(Integer id);

    /**
     * 根据站点ID查询关联的学校信息
     * @param stationId 站点ID
     * @return 学校信息列表
     */
    List<School> findSchoolsByStationId(Integer stationId);
}