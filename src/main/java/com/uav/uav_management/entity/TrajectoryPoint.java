package com.uav.uav_management.entity;

import lombok.Data;

@Data
public class TrajectoryPoint {
    private String time;
    private double latitude;
    private double longitude;
    private double altitude;
    private double speed;
}