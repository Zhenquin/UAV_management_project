package com.uav.uav_management.mapper;

import com.uav.uav_management.entity.FlightSchedule;
import org.apache.ibatis.annotations.Mapper;
import java.util.List;

@Mapper
public interface FlightScheduleMapper {
    List<FlightSchedule> findAll();

    FlightSchedule findById(Long id);

    List<FlightSchedule> findByMissionId(Long missionId);

    List<FlightSchedule> findByUavId(Long uavId);

    List<FlightSchedule> findByPilotId(Long pilotId);

    int insert(FlightSchedule flightSchedule);

    int update(FlightSchedule flightSchedule);

    int deleteById(Long id);
}