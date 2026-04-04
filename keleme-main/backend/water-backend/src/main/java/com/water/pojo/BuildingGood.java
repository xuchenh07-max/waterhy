package com.water.pojo;


import lombok.Data;

import javax.persistence.*;
import java.math.BigDecimal;


@Data
@Table(name = "building_good")
public class BuildingGood {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "building_id")
    private Integer buildingId;

    @Column(name = "good_id")
    private Integer goodId;

    @Column(name = "stock")
    private Integer stock;

    @Column(name = "delivery_fee")
    private BigDecimal deliveryFee;

    @Column(name = "status")
    private Integer status;


}
