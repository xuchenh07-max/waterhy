package com.water.service.impl;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.water.common.JwtTokenUtils;
import com.water.exception.CustomException;
import com.water.mapper.UserMapper;
import com.water.pojo.Params;
import com.water.pojo.User;
import com.water.service.UserService;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;

/**
 * Created with IntelliJ IDEA 2021.
 *
 * @Author: Mr Qin
 * @Date: 2023/09/07/16:14
 * @Description: 业务层接口实现类
 */
@Service
public class UserServiceImpl implements UserService {

    @Resource
    private UserMapper userMapper;

    /**
     * 查询所有
     * @return
     */
    @Override
    public List<User> findAll() {
        return userMapper.selectAll();
    }

    /**
     * 模糊查询、按条件查询、分页查询
     * @param params
     * @return
     */
    @Override
    public PageInfo<User> findBySearch(Params params) {
        PageHelper.startPage(params.getPageNum(), params.getPageSize());
        List<User> list = userMapper.findBySearch(params);
        return PageInfo.of(list);
    }

    /**
     * 新增操作
     * @param user
     */
    @Override
    public void add(User user) {
        if (user.getUsername() == null || "".equals(user.getUsername())) {
            throw new CustomException("用户名不能为空");
        }
        User user1 = userMapper.findByName(user.getUsername());
        if (user1 != null) {
            throw new CustomException("该用户名已存在");
        }
        if (user.getPassword() == null) {
            user.setPassword("123456");
        }
        userMapper.insertSelective(user);
    }

    /**
     * 修改/更新
     * @param user
     */
    @Override
    public void update(User user) {
        userMapper.updateByPrimaryKeySelective(user);
    }

    /**
     * 根据id删除某条记录
     * @param userid
     */
    @Override
    public void delete(Integer userid) {
        userMapper.deleteByPrimaryKey(userid);
    }

    /**
     * 登录接口实现（增加学校ID校验逻辑）
     * @param user
     * @return
     */
    @Override
    public User login(User user) {
        // 1. 非空判断
        if (user.getPhone() == null || "".equals(user.getPhone())) {
            throw new CustomException("手机号不能为空");
        }
        if (user.getPassword() == null || "".equals(user.getPassword())) {
            throw new CustomException("密码不能为空");
        }
        if (user.getStation_id() == null) {
            throw new CustomException("请选择所属学校");
        }

        // 2. 注意这里！！！ 必须调用我们新写的这个方法
        // 之前你的日志显示它在跑：userMapper.findByNameAndPassword
        User user2 = userMapper.findByPhoneAndPassAndStation(user.getPhone(), user.getPassword(), user.getStation_id());

        if (user2 == null) {
            throw new CustomException("手机号、密码或所属学校有误");
        }

        // 3. 生成Token并返回
        String token = JwtTokenUtils.genToken(user2.getUserid().toString(), user2.getPassword());
        user2.setToken(token);
        return user2;
    }

    @Override
    public User findById(Integer userid) {
        return userMapper.selectByPrimaryKey(userid);
    }
}