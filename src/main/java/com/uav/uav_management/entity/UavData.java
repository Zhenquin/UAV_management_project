package com.uav.uav_management.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.time.LocalDateTime;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class UavData {
    
    @JsonProperty(value = "uavSn", defaultValue = "")
    private String uavSn;
    
    @JsonProperty(value = "latitude", defaultValue = "0")
    private Double latitude;
    
    @JsonProperty(value = "longitude", defaultValue = "0")
    private Double longitude;
    
    @JsonProperty(value = "altitude", defaultValue = "0")
    private Double altitude;
    
    @JsonProperty(value = "battery", defaultValue = "0")
    private Integer battery;
    
    @JsonProperty(value = "flightAttitude", defaultValue = "")
    private String flightAttitude;
    
    @JsonProperty(value = "flightSpeed", defaultValue = "0")
    private Double flightSpeed;
    
    @JsonIgnore
    private LocalDateTime updateTime;
}