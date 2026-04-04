package com.water.pojo;

import lombok.Data;

import javax.persistence.*;

/**
 * Created with IntelliJ IDEA 2021.
 *
 * @Author: Mr Qin
 * @Date: 2023/09/06/23:45
 * @Description:
 */
@Data
@Table(name = "user")
public class User {
    //主键 id
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY) //表示主键且自增
    @Column(name = "user_id")  // 明确指定数据库字段名
    private Long userId;


    //学号
    @Column(name = "student_num")
    private String studentNum;

    //用户名
    @Column(name = "username")
    private String username;

    //密码
    @Column(name = "password")
    private String password;

    //新密码
    @Column(name = "newPassword")
    private String newPassword;

    //电话
    @Column(name = "phone")
    private String phone;

    //性别
    @Column(name = "gender")
    private String gender;

    //头像
    @Column(name = "avatar")
    private String avatar;

    //角色
    @Column(name = "role")
    private String role;

    //积分
    @Column(name = "jifen")
    private Integer jifen;

    //学校 id（关联 school 表的 id）
    @Column(name = "school_id")
    private Integer schoolId;

    //水站 id（关联 stations 表的 sid，水站老板和配送员需要设置）
    @Column(name = "station_id")
    private Integer stationId;

    //令牌
    @Transient
    private String token;

    //登录验证码
    @Transient
    private String verCode;

    @Column(name = "status")
    private Integer status;

//    //密码状态（0=初始密码，1=已修改）
//    @Column(name = "password_status")
//    private Integer passwordStatus;

}