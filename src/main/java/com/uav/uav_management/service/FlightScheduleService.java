package com.uav.uav_management.service;

import com.uav.uav_management.entity.FlightSchedule;
import java.util.List;

public interface FlightScheduleService {
    List<FlightSchedule> findAll();

    FlightSchedule findById(Long id);

    List<FlightSchedule> findByMissionId(Long missionId);

    List<FlightSchedule> findByUavId(Long uavId);

    List<FlightSchedule> findByPilotId(Long pilotId);

    boolean insert(FlightSchedule flightSchedule);

    boolean update(FlightSchedule flightSchedule);

    boolean deleteById(Long id);
}