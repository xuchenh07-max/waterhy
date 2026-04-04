package com.water.pojo;


import lombok.Data;

import javax.persistence.*;

@Data
@Table(name = "rel_delivery_range")
public class RelDeliveryRange {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "user_id")
    private Long userId;

    @Column(name = "building_id")
    private Integer buildingId;

}
