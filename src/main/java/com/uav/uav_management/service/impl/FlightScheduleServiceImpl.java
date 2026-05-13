package com.uav.uav_management.service.impl;

import com.uav.uav_management.entity.FlightSchedule;
import com.uav.uav_management.mapper.FlightScheduleMapper;
import com.uav.uav_management.service.FlightScheduleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class FlightScheduleServiceImpl implements FlightScheduleService {

    @Autowired
    private FlightScheduleMapper flightScheduleMapper;

    @Override
    public List<FlightSchedule> findAll() {
        return flightScheduleMapper.findAll();
    }

    @Override
    public FlightSchedule findById(Long id) {
        return flightScheduleMapper.findById(id);
    }

    @Override
    public List<FlightSchedule> findByMissionId(Long missionId) {
        return flightScheduleMapper.findByMissionId(missionId);
    }

    @Override
    public List<FlightSchedule> findByUavId(Long uavId) {
        return flightScheduleMapper.findByUavId(uavId);
    }

    @Override
    public List<FlightSchedule> findByPilotId(Long pilotId) {
        return flightScheduleMapper.findByPilotId(pilotId);
    }

    @Override
    public boolean insert(FlightSchedule flightSchedule) {
        return flightScheduleMapper.insert(flightSchedule) > 0;
    }

    @Override
    public boolean update(FlightSchedule flightSchedule) {
        return flightScheduleMapper.update(flightSchedule) > 0;
    }

    @Override
    public boolean deleteById(Long id) {
        return flightScheduleMapper.deleteById(id) > 0;
    }
}