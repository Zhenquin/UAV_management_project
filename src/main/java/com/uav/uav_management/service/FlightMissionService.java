package com.uav.uav_management.service;

import com.uav.uav_management.entity.FlightMission;
import java.util.List;

public interface FlightMissionService {
    List<FlightMission> findAll();

    FlightMission findById(Long id);

    List<FlightMission> findByCreatorId(Long creatorId);

    List<FlightMission> findByMissionName(String missionName);

    boolean insert(FlightMission flightMission);

    boolean update(FlightMission flightMission);

    boolean deleteById(Long id);
}