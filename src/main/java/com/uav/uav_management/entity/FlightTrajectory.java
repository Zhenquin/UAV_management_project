package com.uav.uav_management.entity;

import java.time.LocalDateTime;
import lombok.Data;

@Data
public class FlightTrajectory {
    private Long id;
    private Long scheduleId;
    private String uavSn;
    private LocalDateTime recordTime;
    private Double latitude;
    private Double longitude;
    private Double altitude;
    private Double speed;
    private Double heading;
    private Integer battery;
    private String flightStatus;
}
