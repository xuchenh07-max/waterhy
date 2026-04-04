package com.water.service.impl;

import com.alibaba.excel.util.StringUtils;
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

@Service
public class UserServiceImpl implements UserService {

    @Resource
    private UserMapper userMapper;

    @Override
    public List<User> findAll() {
        return userMapper.selectAll();
    }

    @Override
    public PageInfo<User> findBySearch(Params params) {
        PageHelper.startPage(params.getPageNum(), params.getPageSize());
        List<User> list = userMapper.findBySearch(params);
        return PageInfo.of(list);
    }

    @Override
    public void add(User user) {
        if (user.getStudentNum() == null || "".equals(user.getStudentNum())) {
            throw new CustomException("学号不能为空");
        }
        User user1 = userMapper.findByName(user.getStudentNum());
        if (user1 != null) {
            throw new CustomException("该学号已存在");
        }
        if (user.getPassword() == null) {
            user.setPassword("123456");
        }
        userMapper.insertSelective(user);
    }

    @Override
    public void update(User user) {
        userMapper.updateByPrimaryKeySelective(user);
    }

    @Override
    public void delete(Integer userid) {
        userMapper.deleteByPrimaryKey(userid);
    }

    @Override
    public User login(User user) {
        // 1. 非空判断
        if (StringUtils.isBlank(user.getPassword())) {
            throw new CustomException("密码不能为空");
        }
        if (StringUtils.isBlank(user.getPhone()) && StringUtils.isBlank(user.getStudentNum())) {
            throw new CustomException("手机号或学号不能为空");
        }

        // 2. 系统管理员特权登录
        if ("18888888888".equals(user.getPhone())) {
            User adminUser = userMapper.findByPhoneAndPassAndStation(user.getPhone(), user.getPassword(), null);
            if (adminUser == null) {
                throw new CustomException("管理员账号或密码错误");
            }
            adminUser.setRole("ROLE_ADMIN");
            String token = JwtTokenUtils.genToken(adminUser.getUserId().toString(), adminUser.getPassword());
            adminUser.setToken(token);
            return adminUser;
        }

        User loginUser = null;

        // 3. 商家登录（传了手机号）
        if (StringUtils.isNotBlank(user.getPhone())) {
            User existing = userMapper.findByPhone(user.getPhone());
            if (existing == null) {
                throw new CustomException("手机号不存在");
            }
            loginUser = userMapper.findByPhoneAndPassAndStation(user.getPhone(), user.getPassword(), null);
            if (loginUser == null) {
                throw new CustomException("手机号或密码错误");
            }
            loginUser.setRole("ROLE_BOSS"); // 商家固定角色
            
            // 检查老板是否关联了水站
            if (loginUser.getStationId() == null) {
                throw new CustomException("该账号未关联水站，请联系管理员分配");
            }
        }
        // 4. 学生登录（传了学号 + 学校）
        else {
            if (StringUtils.isBlank(user.getStudentNum())) {
                throw new CustomException("学号不能为空");
            }
            if (user.getSchoolId() == null) {
                throw new CustomException("请选择学校");
            }

            loginUser = userMapper.findByStudentNumAndPassAndSchoolId(
                    user.getStudentNum(), user.getPassword(), user.getSchoolId());

            if (loginUser == null) {
                throw new CustomException("学号或密码错误");
            }

            // 学生自动判断角色：有配送站 → 配送员，否则普通用户
            if (loginUser.getStationId() != null) {
                loginUser.setRole("ROLE_DELIVERY");
            } else {
                loginUser.setRole("ROLE_CONSUMER");
            }
        }

        // 5. 生成 token
        String token = JwtTokenUtils.genToken(loginUser.getUserId().toString(), loginUser.getPassword());
        loginUser.setToken(token);
        
        // 打印调试信息（仅开发环境）
        System.out.println("=== 登录用户信息 ===");
        System.out.println("UserID: " + loginUser.getUserId());
        System.out.println("Role: " + loginUser.getRole());
        System.out.println("StationID: " + loginUser.getStationId());
        System.out.println("SchoolID: " + loginUser.getSchoolId());
        System.out.println("===================");

        return loginUser;
    }



    @Override
    public User findById(Integer userid) {
        return userMapper.selectByPrimaryKey(userid);
    }
}
