package com.uav.uav_management.entity;

import java.time.LocalDateTime;
import java.util.List;
import lombok.Data;

@Data
public class FlightMission {
    private Long id;
    private String missionName;
    private Long creatorId;
    private List<Waypoint> waypoints;
    private List<Long> airspaceZoneIds;
    private LocalDateTime createTime;
}