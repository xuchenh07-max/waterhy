package com.water.pojo;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import javax.persistence.*;

/**
 * @Author Alin
 * @date 2023/9/13 013 15:47
 * @Description:
 */
@Data
@Table(name = "address")
public class Address {
    //主键id
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY) //表示主键且自增
    private Long addressid;

    //用户名
    @Column(name = "student_num")
    private String student_num;

    //收货手机号
    @Column(name = "phone")
    private String phone;

    //房间号/寝室号
    @Column(name = "room_number")
    @JsonProperty("room_number")
    private String roomNumber;

    //是否默认收货地址
    @Column(name = "isdefault")
    @JsonProperty("isdefault")
    private String isdefault;

    //用户ID
    @Column(name = "address_userid")
    @JsonProperty("address_userid")
    private Long address_userid;

    //收获地址的经度
    @Column(name = "jingdu")
    @JsonProperty("jingdu")
    private String jingdu;

    //收获地址的纬度
    @Column(name = "weidu")
    @JsonProperty("weidu")
    private String weidu;

    //楼宇ID
    @Column(name = "building_id")
    @JsonProperty("building_id")
    private Integer buildingId;

    @Transient
    private String name;

    @Transient
    private String buildingName;  // 楼宇名称（用于前端显示）

}
