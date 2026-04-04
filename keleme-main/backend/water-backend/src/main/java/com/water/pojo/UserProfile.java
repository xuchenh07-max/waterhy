package com.water.pojo;


import lombok.Data;

import javax.persistence.*;

@Data
@Table(name = "user_profile")
public class UserProfile {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long userId;

    @Column(name = "building_id")
    private Integer buildingId;

    @Column(name = "room_number")
    private String roomNumber;


}
