package com.water.mapper;

import com.water.pojo.Params;
import com.water.pojo.School;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.springframework.stereotype.Repository;
import tk.mybatis.mapper.common.Mapper;

import java.util.List;

/**
 * @Author Alin
 * @date 2026/02/27
 * @Description: 学校信息持久层
 */
@Repository
public interface SchoolMapper extends Mapper<School> {

    /**
     * 分页及模糊查询（对应 SchoolMapper.xml 中的实现）
     */
    List<School> findBySearch(@Param("params") Params params);

    /**
     * 根据学校名称查询单条记录
     */
    @Select("select * from school where name = #{name} limit 1;")
    School findByName(@Param("name") String name);

}