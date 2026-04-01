package com.water.pojo;

import lombok.Data;

import javax.persistence.*;
import java.io.Serializable;

/**
 * Created with IntelliJ IDEA 2021.
 *
 * @Author: Mr Qin
 * @Date: 2023/09/11/16:52
 * @Description:
 */
@Data
@Table(name = "stations")
public class Stations {
    //主键 id
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY) //表示主键且自增
    private Integer sid;

    //水站名称
    @Column(name = "sname")
    private String sname;

    //水站地址
    @Column(name = "address")
    private String address;

    //负责人
    @Column(name = "manager")
    private String manager;

    //负责人电话
    @Column(name = "telephone")
    private String telephone;

    //纬度
    @Column(name = "weidu")
    private String weidu;

    //经度
    @Column(name = "jingdu")
    private String jingdu;

    //配送距离
    @Column(name = "distribution")
    private String distribution;


    //以下字段不存入数据库，仅用于接收前端传递的老板信息
    @Transient
    private String bossPhone;

    @Transient
    private String bossPassword;

    // 最小修改：新增老板性别临时字段，用于接收前端传值
    @Transient
    private String bossGender;
}