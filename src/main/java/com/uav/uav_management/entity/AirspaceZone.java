package com.uav.uav_management.entity;

import java.time.LocalDateTime;
import lombok.Data;
import org.locationtech.jts.geom.MultiPolygon;

@Data
public class AirspaceZone {
    private Long id;
    private String name;
    private MultiPolygon geom;
    private Double minAlt;
    private Double maxAlt;
    private ApplicationStatus applicationStatus;
    private LocalDateTime createTime;

    public enum ApplicationStatus {
        PENDING,
        APPROVED,
        REJECTED
    }
}