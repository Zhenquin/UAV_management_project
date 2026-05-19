package com.uav.uav_management.service;

import com.uav.uav_management.entity.FlightTrajectory;
import java.time.LocalDateTime;
import java.util.List;

public interface FlightTrajectoryService {
    List<FlightTrajectory> findAll();

    FlightTrajectory findById(Long id);

    List<FlightTrajectory> findByScheduleId(Long scheduleId);

    List<FlightTrajectory> findByUavSn(String uavSn);

    List<FlightTrajectory> findByTimeRange(LocalDateTime startTime, LocalDateTime endTime);

    List<FlightTrajectory> findByUavSnAndTimeRange(String uavSn, LocalDateTime startTime, LocalDateTime endTime);

    boolean insert(FlightTrajectory trajectory);

    boolean deleteById(Long id);

    boolean deleteOldData(LocalDateTime beforeTime);
}
