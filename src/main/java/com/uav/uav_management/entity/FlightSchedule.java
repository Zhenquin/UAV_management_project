package com.uav.uav_management.entity;

import java.time.LocalDateTime;
import lombok.Data;

@Data
public class FlightSchedule {
    private Long id;
    private Long missionId;
    private Long uavId;
    private Long pilotId;
    private Long applicationId;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private String status;
}
