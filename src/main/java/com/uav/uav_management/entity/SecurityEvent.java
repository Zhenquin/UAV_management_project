package com.uav.uav_management.entity;

import java.time.LocalDateTime;
import lombok.Data;

@Data
public class SecurityEvent {
    private Long id;
    private Long scheduleId;
    private String uavSn;
    private LocalDateTime eventTime;
    private String eventType;
    private String eventLevel;
    private String description;
    private Double latitude;
    private Double longitude;
    private Boolean handled;
    private String handleNote;
}
