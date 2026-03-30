package com.water.controller;

import com.github.pagehelper.PageInfo;
import com.water.common.AutoLog;
import com.water.common.CaptureConfig;
import com.water.common.R;
import com.water.pojo.Params;
import com.water.pojo.User;
import com.water.service.UserService;
import com.wf.captcha.utils.CaptchaUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.*;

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

    /**
     * 登录+验证码（增加学校选择逻辑）
     * @param user
     * @return
     */
    @PostMapping("/login")
    @AutoLog("登录该系统")
    public R login(@RequestBody User user, @RequestParam String key, HttpServletRequest request){
        // 1. 判断验证码对不对
        if (user.getVerCode() == null || !user.getVerCode().toLowerCase().equals(CaptureConfig.CAPTURE_MAP.get(key))){
            CaptchaUtil.clear(request);
            return R.error("验证码输入错误");
        }
        // 使用 || (或) 逻辑，同时兼容管理员和老板
        if (("18888888888".equals(user.getPhone()) || "18888888887".equals(user.getPhone()))
                && user.getStation_id() == null) {
            user.setStation_id(0);
        }

        // 2. 校验学校是否选择
        if (user.getStation_id() == null) {
            return R.error("请选择所属学校");
        }

        // 3. 执行登录逻辑
        User loginUser = userService.login(user);

        // 4. 清除验证码缓存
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
    @PostMapping
    @AutoLog("修改用户信息")
    public R save(@RequestBody User user){
        if (user.getUserid() == null){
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
}