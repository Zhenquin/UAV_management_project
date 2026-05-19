package com.uav.uav_management.service.impl;

import com.uav.uav_management.entity.FlightTrajectory;
import com.uav.uav_management.mapper.FlightTrajectoryMapper;
import com.uav.uav_management.service.FlightTrajectoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class FlightTrajectoryServiceImpl implements FlightTrajectoryService {

    @Autowired
    private FlightTrajectoryMapper flightTrajectoryMapper;

    @Override
    public List<FlightTrajectory> findAll() {
        return flightTrajectoryMapper.findAll();
    }

    @Override
    public FlightTrajectory findById(Long id) {
        return flightTrajectoryMapper.findById(id);
    }

    @Override
    public List<FlightTrajectory> findByScheduleId(Long scheduleId) {
        return flightTrajectoryMapper.findByScheduleId(scheduleId);
    }

    @Override
    public List<FlightTrajectory> findByUavSn(String uavSn) {
        return flightTrajectoryMapper.findByUavSn(uavSn);
    }

    @Override
    public List<FlightTrajectory> findByTimeRange(LocalDateTime startTime, LocalDateTime endTime) {
        return flightTrajectoryMapper.findByTimeRange(startTime, endTime);
    }

    @Override
    public List<FlightTrajectory> findByUavSnAndTimeRange(String uavSn, LocalDateTime startTime, LocalDateTime endTime) {
        return flightTrajectoryMapper.findByUavSnAndTimeRange(uavSn, startTime, endTime);
    }

    @Override
    public boolean insert(FlightTrajectory trajectory) {
        return flightTrajectoryMapper.insert(trajectory) > 0;
    }

    @Override
    public boolean deleteById(Long id) {
        return flightTrajectoryMapper.deleteById(id) > 0;
    }

    @Override
    public boolean deleteOldData(LocalDateTime beforeTime) {
        return flightTrajectoryMapper.deleteByTimeRange(beforeTime) > 0;
    }
}
