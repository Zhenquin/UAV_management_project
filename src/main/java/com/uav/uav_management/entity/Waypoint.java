package com.uav.uav_management.entity;

import lombok.Data;

@Data
public class Waypoint {
    private Integer order;
    private Double lng;
    private Double lat;
    private Double alt;
    private String action;
}