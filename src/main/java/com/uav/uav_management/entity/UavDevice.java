package com.uav.uav_management.entity;

import java.time.LocalDateTime;
import lombok.Data;

@Data
public class UavDevice {
    private Long id;
    private String uavSn;
    private String model;
    private Long ownerId;
    private String status;
    private LocalDateTime createTime;
}
