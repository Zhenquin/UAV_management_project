package com.uav.uav_management.service.impl;

import com.uav.uav_management.entity.FlightMission;
import com.uav.uav_management.mapper.FlightMissionMapper;
import com.uav.uav_management.service.FlightMissionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
public class FlightMissionServiceImpl implements FlightMissionService {

    @Autowired
    private FlightMissionMapper flightMissionMapper;

    @Override
    public List<FlightMission> findAll() {
        List<FlightMission> missions = flightMissionMapper.findAll();
        missions.forEach(this::loadAirspaceZoneIds);
        return missions;
    }

    @Override
    public FlightMission findById(Long id) {
        FlightMission mission = flightMissionMapper.findById(id);
        if (mission != null) {
            loadAirspaceZoneIds(mission);
        }
        return mission;
    }

    @Override
    public List<FlightMission> findByCreatorId(Long creatorId) {
        List<FlightMission> missions = flightMissionMapper.findByCreatorId(creatorId);
        missions.forEach(this::loadAirspaceZoneIds);
        return missions;
    }

    @Override
    public List<FlightMission> findByMissionName(String missionName) {
        List<FlightMission> missions = flightMissionMapper.findByMissionName(missionName);
        missions.forEach(this::loadAirspaceZoneIds);
        return missions;
    }

    @Override
    @Transactional
    public boolean insert(FlightMission flightMission) {
        int result = flightMissionMapper.insert(flightMission);
        if (result > 0 && flightMission.getAirspaceZoneIds() != null && !flightMission.getAirspaceZoneIds().isEmpty()) {
            Long missionId = flightMission.getId();
            for (Long airspaceId : flightMission.getAirspaceZoneIds()) {
                flightMissionMapper.insertMissionAirspace(missionId, airspaceId);
            }
        }
        return result > 0;
    }

    @Override
    @Transactional
    public boolean update(FlightMission flightMission) {
        int result = flightMissionMapper.update(flightMission);
        if (result > 0) {
            flightMissionMapper.deleteMissionAirspace(flightMission.getId());
            if (flightMission.getAirspaceZoneIds() != null && !flightMission.getAirspaceZoneIds().isEmpty()) {
                Long missionId = flightMission.getId();
                for (Long airspaceId : flightMission.getAirspaceZoneIds()) {
                    flightMissionMapper.insertMissionAirspace(missionId, airspaceId);
                }
            }
        }
        return result > 0;
    }

    @Override
    public boolean deleteById(Long id) {
        return flightMissionMapper.deleteById(id) > 0;
    }

    private void loadAirspaceZoneIds(FlightMission mission) {
        List<Long> airspaceIds = flightMissionMapper.findAirspaceIdsByMissionId(mission.getId());
        mission.setAirspaceZoneIds(airspaceIds);
    }
}