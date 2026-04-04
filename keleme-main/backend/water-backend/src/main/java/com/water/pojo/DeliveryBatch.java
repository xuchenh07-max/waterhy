package com.water.pojo;


import lombok.Data;

import javax.persistence.*;
import java.time.LocalDateTime;

@Data
@Table(name = "delivery_batch")
public class DeliveryBatch {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "building_id")
    private Integer buildingId;

    @Column(name = "user_id")
    private Long userId;

    @Column(name = "empty_collected")
    private Integer emptyCollected;

    @Column(name = "status")
    private Integer status;

    @Column(name = "create_time")
    private LocalDateTime createTime;

    @Column(name = "finish_time")
    private LocalDateTime finishTime;




}
