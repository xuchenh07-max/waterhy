package com.water.pojo;

import lombok.Data;
import javax.persistence.*;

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
}