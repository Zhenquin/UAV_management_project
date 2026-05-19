package com.uav.uav_management.entity;

import java.math.BigDecimal;
import java.time.LocalDate;
import lombok.Data;

@Data
public class FlightStatistics {
    private Long id;
    private LocalDate statDate;
    private String statType;
    private Integer totalFlights;
    private Integer totalFlightTime;
    private Integer completedMissions;
    private Integer cancelledMissions;
    private BigDecimal avgBatteryUsage;
    private Integer totalUavsUsed;
    private Integer totalPilotsActive;
}
