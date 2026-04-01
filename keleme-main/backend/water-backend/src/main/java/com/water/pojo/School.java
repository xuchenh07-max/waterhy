package com.water.pojo;

import lombok.Data;
import javax.persistence.*;
import java.util.Date;

/**
 * @Author Alin
 * @date 2026/02/27
 * @Description: 学校实体类
 */
@Data
@Table(name = "school")
public class School {
    // 主键id
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    // 学校名称
    @Column(name = "name")
    private String name;

    // 学校编码（用于批量导入学生时的唯一识别码）
    @Column(name = "code")
    private String code;

    // 该学校选择的水站 id（关联 stations 表的 sid）
    @Column(name = "station_id")
    private Integer station_id;

    // 学校详细地址（方便水站配送定位）
    @Column(name = "address")
    private String address;

    // 状态：1 启用，0 禁用
    @Column(name = "status")
    private Integer status;

    // 创建时间
    @Column(name = "create_time")
    private Date createTime;

    // School.java 中添加
    @Transient  // 或者是普通的字段，只要不加 @Column，通用Mapper就不会把它当做数据库表字段
    private String stationName;


}