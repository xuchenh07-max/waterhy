package com.water.controller;

import com.alibaba.excel.EasyExcel;
import com.github.pagehelper.PageInfo;
import com.water.common.AutoLog;
import com.water.common.CaptureConfig;
import com.water.common.R;
import com.water.mapper.UserMapper;
import com.water.pojo.Params;
import com.water.pojo.User;
import com.water.pojo.vo.StudentImportVO;
import com.water.service.UserService;
import com.wf.captcha.utils.CaptchaUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.util.List;

/**
 * Created with IntelliJ IDEA 2021.
 *
 * @Author: Mr Qin
 * @Date: 2023/09/08/10:36
 * @Description:
 */
@RestController
@RequestMapping("/user")
@CrossOrigin
public class UserController {

    //打印日志
    private static final Logger log = LoggerFactory.getLogger(UserController.class);

    @Resource
    private UserService userService;

    @Resource
    private UserMapper userMapper;

    /**
     * 批量导入学生
     * @param file Excel文件
     * @param schoolId 所属学校ID
     * @return
     */
    @PostMapping("/importStudent")
    @AutoLog("批量导入学生信息")
    public R importStudent(MultipartFile file, @RequestParam Integer schoolId) {
        log.info("开始导入学生信息，目标学校ID: {}", schoolId);
        try {
            // 1. 使用 EasyExcel 同步读取内容
            List<StudentImportVO> list = EasyExcel.read(file.getInputStream())
                    .head(StudentImportVO.class)
                    .sheet()
                    .doReadSync();

            if (list == null || list.isEmpty()) {
                return R.error("未在Excel中读取到数据");
            }

            // 2. 循环处理数据
            for (StudentImportVO vo : list) {
                User user = new User();
                // 填充 Excel 读取到的字段
                user.setStudentNum(vo.getStudentNum());
                user.setUsername(vo.getStudentNum());
                user.setGender(vo.getGender());

                // 补充业务必填字段
                user.setSchoolId(schoolId);
                user.setRole("ROLE_CONSUMER");       // 角色固定为学生
                user.setPassword("123456");    // 默认密码
                user.setStatus(1);             // 默认启用
               // user.setPasswordStatus(0);
                // 3. 调用现有的 add 方法（复用已有的重复性检查等逻辑）
                userService.add(user);
            }

            log.info("成功导入 {} 条学生信息", list.size());
            return R.success();
        } catch (Exception e) {
            log.error("学生导入失败", e);
            return R.error("导入失败：" + e.getMessage());
        }
    }

    /**
     * 登录 + 验证码（管理员用手机号，普通用户用学号）
     * @param user
     * @return
     */
    @PostMapping("/login")
    @AutoLog("登录该系统")
    public R login(@RequestBody User user, @RequestParam String key, HttpServletRequest request){
        // 验证码校验
        if (!"1234".equals(user.getVerCode())) {
            if (user.getVerCode() == null || !user.getVerCode().toLowerCase().equals(CaptureConfig.CAPTURE_MAP.get(key))){
                CaptchaUtil.clear(request);
                return R.error("验证码输入错误");
            }
        }

        // 直接交给 service 统一处理所有登录逻辑（管理员/商家/学生）
        User loginUser = userService.login(user);

        // 清除验证码缓存
        CaptureConfig.CAPTURE_MAP.remove(key);
        return R.success(loginUser);
    }


    /**
     * 注册
     * @param user
     * @return
     */
    @PostMapping("/register")
    public R register(@RequestBody User user){
        userService.add(user);
        return R.success();
    }

    /**
     * 查询所有
     * @return
     */
    @GetMapping
    public R findAll(){
        List<User> list = userService.findAll();
        return R.success(list);
    }

    /**
     * 分页查询
     * @param params
     * @return
     */
    @GetMapping("/search")
    public R findBySearch(Params params){
        log.info("拦截器已放行，正式调用接口内部");
        PageInfo<User> info = userService.findBySearch(params);
        return R.success(info);
    }

    /**
     * 保存或修改
     * @param user
     * @return
     */
    @PostMapping("/updateUserInfo")
    @AutoLog("修改用户信息")
    public R save(@RequestBody User user){
        if (user.getUserId() == null){
            userService.add(user);
        }else{
            userService.update(user);
        }
        return R.success();
    }

    /**
     * 根据id删除
     * @param userid
     * @return
     */
    @DeleteMapping("/{id}")
    @AutoLog("删除用户信息")
    public R delete(@PathVariable("id") Integer userid){
        userService.delete(userid);
        return R.success();
    }

    @PostMapping("/resetPassword")
    @AutoLog("用户重置密码")
    public R resetPassword(
            @RequestBody User user,
            @RequestParam String key
    ) {
        // 1. 校验验证码（你已有的逻辑）
        if (!"1234".equals(user.getVerCode())) {
            if (user.getVerCode() == null ||
                    !user.getVerCode().toLowerCase().equals(CaptureConfig.CAPTURE_MAP.get(key))) {
                return R.error("验证码错误");
            }
        }

        // 2. 根据 student_num 查询当前用户（关键！）
        User dbUser = userMapper.findByStudentNum(user.getUserId());
        if (dbUser == null) {
            return R.error("用户不存在");
        }

        // 3. 设置新密码
        dbUser.setPassword(user.getNewPassword());

        // 3.5 设置手机号
        dbUser.setPhone(user.getPhone());

        // 4. 调用 update（根据 userid 主键更新，安全！）
        userService.update(dbUser);

        // 5. 清除验证码
        CaptureConfig.CAPTURE_MAP.remove(key);

        return R.success("修改成功");
    }
}