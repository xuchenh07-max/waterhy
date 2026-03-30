package com.water.controller;

import com.water.common.R;
import com.water.pojo.School;
import com.water.service.SchoolService;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

/**
 * @Author Alin
 * @date 2026/02/27
 * @Description: TODO:学校信息控制层
 */
@RestController
@RequestMapping("/school")
@CrossOrigin
public class SchoolController {

    @Resource
    private SchoolService schoolService;

    /**
     * 查询所有已开通合作的学校列表
     * 用于小程序登录页的选择器填充
     * @return 包含学校列表的通用结果
     */
    @GetMapping
    public R findAll() {
        // 调用 Service 层获取所有学校数据
        List<School> list = schoolService.findAll();
        return R.success(list);
    }

    /**
     * 根据 ID 获取单个学校详情
     * @param id 学校主键
     * @return
     */
    @GetMapping("/{id}")
    public R findById(@PathVariable("id") Integer id) {
        School school = schoolService.findById(id);
        return R.success(school);
    }

    /**
     * 新增或更新学校信息（后台管理系统使用）
     * @param school 学校对象
     * @return
     */
    @PostMapping
    public R save(@RequestBody School school) {
        // 参考你的 EmployeeController 逻辑：id 为空则新增，不为空则修改
        if (school.getId() == null) {
            schoolService.add(school);
        } else {
            schoolService.update(school);
        }
        return R.success();
    }

    /**
     * 删除学校记录
     * @param id
     * @return
     */
    @DeleteMapping("/{id}")
    public R delete(@PathVariable("id") Integer id) {
        schoolService.delete(id);
        return R.success();
    }
}