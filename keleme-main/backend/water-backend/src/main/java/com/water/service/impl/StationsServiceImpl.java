package com.water.service.impl;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.water.mapper.StationsMapper;
import com.water.mapper.UserMapper;
import com.water.pojo.Params;
import com.water.pojo.Stations;
import com.water.pojo.User;
import com.water.service.StationsService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional; // 开启事务

import javax.annotation.Resource;
import java.util.List;

/**
 * Created with IntelliJ IDEA 2021.
 *
 * @Author: Mr Qin
 * @Date: 2023/09/11/17:01
 * @Description:
 */
@Service
public class StationsServiceImpl implements StationsService {

    @Resource
    private StationsMapper stationsMapper;

    @Resource
    private UserMapper userMapper;

    /**
     * 模糊查询、按条件查询、分页查询
     * TODO:开始分页
     * Params:
     * pageNum – 页码
     * pageSize – 每页显示数量
     * @param params
     * @return
     */
    @Override
    public PageInfo<Stations> findBySearch(Params params) {
        PageHelper.startPage(params.getPageNum(),params.getPageSize());
        List<Stations> list = stationsMapper.findBySearch(params);
        return PageInfo.of(list);
    }

    /**
     * 查询全部水站
     * @return
     */
    @Override
    public List<Stations> findAll() {
        return stationsMapper.selectAll();
    }

    /**
     * 新增水站并同时创建老板账号
     * @param stations 包含 bossPhone 和 bossPassword 字段
     */
    @Override
    @Transactional(rollbackFor = Exception.class) // 最小修改：增加事务注解，保证双表操作原子性
    public void addWithBoss(Stations stations) {
        // 1. 保存水站信息 (tk.mybatis 插入后会自动回写 sid 到对象中)
        stationsMapper.insertSelective(stations);

        // 2. 获取生成的水站 ID
        Integer stationId = stations.getSid();

        // 3. 创建老板账号 (根据合二为一逻辑：使用 telephone 作为登录 phone)
        User boss = new User();
        // 手机号使用水站的联系电话
        boss.setPhone(stations.getTelephone());
        // 密码使用前端传来的字段
        boss.setPassword(stations.getBossPassword() != null ? stations.getBossPassword() : "123456");
        // 负责人姓名
        boss.setStudentNum(stations.getManager());
        // 性别使用前端传递的字段
        boss.setGender(stations.getBossGender());
        // 固定角色为老板
        boss.setRole("ROLE_BOSS");
        // 关联所属水站 ID
        boss.setStationId(stationId);
        // 初始化积分和学校 ID
        boss.setJifen(0);
        boss.setSchoolId(0);

        userMapper.insertSelective(boss);
    }

    /**
     * 新增水站
     * @param stations
     */
    @Override
    public void add(Stations stations) {
        stationsMapper.insertSelective(stations);
    }

    /**
     * 更新水站信息
     * @param stations
     */
    @Override
    public void update(Stations stations) {
        stationsMapper.updateByPrimaryKeySelective(stations);
    }


    /**
     * 根据 id 删除水站
     * @param sid
     */
    @Override
    public void delete(Integer sid) {
        stationsMapper.deleteByPrimaryKey(sid);
    }

}