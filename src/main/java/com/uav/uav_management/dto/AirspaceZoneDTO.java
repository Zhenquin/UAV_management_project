package com.uav.uav_management.dto;

import lombok.Data;

@Data
public class AirspaceZoneDTO {
    private Long id;
    private String name;
    private String geojson;
    private Double minAlt;
    private Double maxAlt;
    private String applicationStatus;
    private String createTime;
}
