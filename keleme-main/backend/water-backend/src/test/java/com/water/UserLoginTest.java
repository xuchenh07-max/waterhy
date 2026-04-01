package com.water;

import com.water.pojo.User;
import com.water.service.UserService;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import javax.annotation.Resource;

/**
 * 登录逻辑专项测试类
 * 覆盖数据库现有数据：admin(0), 2022589(2)
 */
@SpringBootTest
public class UserLoginTest {

    @Resource
    private UserService userService;

    @Test
    void testLoginFlow() {
        // --- 测试 1: 验证数据库已有用户 (对应你截图中的 ID 3) ---
        System.out.println("====== 开始测试：已有用户登录 ======");
        User existingUser = new User();
        existingUser.setStudent_id("2022589"); // 截图中的学号
        existingUser.setPassword("123456");     // 截图中的密码
        existingUser.setSchool_id(2);          // 截图中的北京大学 ID

        try {
            User res1 = userService.login(existingUser);
            System.out.println("测试成功！登录返回 Token: " + res1.getToken());
        } catch (Exception e) {
            System.err.println("测试失败：" + e.getMessage());
        }




        // --- 测试 2: 验证方案A (不存在的用户 + 初始密码) ---
        System.out.println("\n====== 开始测试：方案A自动注册 ======");
        User newUser = new User();
        newUser.setStudent_id("TEST999"); // 一个数据库里绝对没有的学号
        newUser.setPassword("123456");    // 必须是初始密码
        newUser.setStation_id(1);         // 清华大学

        try {
            User res2 = userService.login(newUser);
            System.out.println("方案A成功！新用户已自动创建并登录，ID为: " + res2.getUserid());
        } catch (Exception e) {
            System.err.println("方案A失败：" + e.getMessage());
        }

        // --- 测试 3: 验证异常情况 (学号为空) ---
        System.out.println("\n====== 开始测试：边界值校验 (学号为空) ======");
        User nullUser = new User();
        nullUser.setStudent_id("");

        try {
            userService.login(nullUser);
        } catch (Exception e) {
            System.out.println("预期捕获异常成功: " + e.getMessage()); // 应该打印：学号不能为空
        }
    }
}