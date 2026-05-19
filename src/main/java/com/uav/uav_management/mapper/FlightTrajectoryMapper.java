package com.uav.uav_management.mapper;

import com.uav.uav_management.entity.FlightTrajectory;
import org.apache.ibatis.annotations.Mapper;
import java.time.LocalDateTime;
import java.util.List;

@Mapper
public interface FlightTrajectoryMapper {
    List<FlightTrajectory> findAll();

    FlightTrajectory findById(Long id);

    List<FlightTrajectory> findByScheduleId(Long scheduleId);

    List<FlightTrajectory> findByUavSn(String uavSn);

    List<FlightTrajectory> findByTimeRange(LocalDateTime startTime, LocalDateTime endTime);

    List<FlightTrajectory> findByUavSnAndTimeRange(String uavSn, LocalDateTime startTime, LocalDateTime endTime);

    int insert(FlightTrajectory trajectory);

    int deleteById(Long id);

    int deleteByTimeRange(LocalDateTime beforeTime);
}
