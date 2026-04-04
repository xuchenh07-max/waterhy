package com.water.controller;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.water.common.R;
import com.water.pojo.Params;
import com.water.pojo.School;
import com.water.service.SchoolService;
import com.water.mapper.SchoolMapper;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

/**
 * @Author Alin
 * @date 2026/02/27
 * @Description: 学校管理控制层
 */
@RestController
@RequestMapping("/school")
public class SchoolController {

    @Resource
    private SchoolService schoolService;

    @Resource
    private SchoolMapper schoolMapper; // 用于 Controller 层直接分页查询

    /**
     * 查询全部学校（用于小程序端下拉框）
     * 对应请求：GET /api/school
     */
    @GetMapping
    public R findAll() {
        List<School> list = schoolService.findAll();
        return R.success(list);
    }

    /**
     * 分页及模糊查询（用于后台管理端表格）
     * 对应请求：GET /api/school/search
     */
    @GetMapping("/search")
    public R findBySearch(Params params) {
        // 1. 开启分页
        PageHelper.startPage(params.getPageNum(), params.getPageSize());
        // 2. 调用 Mapper 中的模糊查询
        List<School> list = schoolMapper.findBySearch(params);
        // 3. 封装 PageInfo
        PageInfo<School> info = new PageInfo<>(list);
        return R.success(info);
    }

    /**
     * 新增或修改学校
     * 对应请求：POST /api/school
     */
    @PostMapping
    public R save(@RequestBody School school) {
        if (school.getId() == null) {
            // 新增
            schoolService.add(school);
        } else {
            // 修改
            schoolService.update(school);
        }
        return R.success();
    }

    /**
     * 根据 ID 删除学校
     * 对应请求：DELETE /api/school/{id}
     */
    @DeleteMapping("/{id}")
    public R delete(@PathVariable("id") Integer id) {
        schoolService.delete(id);
        return R.success();
    }

    /**
     * 根据 ID 查询学校详情
     */
    @GetMapping("/{id}")
    public R findById(@PathVariable("id") Integer id) {
        School school = schoolService.findById(id);
        return R.success(school);
    }
    
    /**
     * 根据站点 ID 查询学校列表
     * 对应请求：GET /api/school/byStation/{stationId}
     */
    @GetMapping("/byStation/{stationId}")
    public R findSchoolsByStationId(@PathVariable("stationId") Integer stationId) {
        System.out.println("=== 接收到请求：根据站点 ID 查询学校 ===");
        System.out.println("stationId: " + stationId);
        List<School> schools = schoolService.findSchoolsByStationId(stationId);
        System.out.println("查询结果数量：" + (schools != null ? schools.size() : 0));
        return R.success(schools);
    }
}