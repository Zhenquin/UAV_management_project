package com.uav.uav_management.service.impl;

import com.uav.uav_management.entity.AirspaceZone;
import com.uav.uav_management.mapper.AirspaceZoneMapper;
import com.uav.uav_management.service.AirspaceZoneService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class AirspaceZoneServiceImpl implements AirspaceZoneService {

    @Autowired
    private AirspaceZoneMapper airspaceZoneMapper;

    @Override
    public List<AirspaceZone> findAll() {
        return airspaceZoneMapper.findAll();
    }

    @Override
    public AirspaceZone findById(Long id) {
        return airspaceZoneMapper.findById(id);
    }

    @Override
    public List<AirspaceZone> findByName(String name) {
        return airspaceZoneMapper.findByName(name);
    }

    @Override
    public List<AirspaceZone> findByApplicationStatus(AirspaceZone.ApplicationStatus status) {
        return airspaceZoneMapper.findByApplicationStatus(status);
    }

    @Override
    public boolean insert(AirspaceZone airspaceZone) {
        return airspaceZoneMapper.insert(airspaceZone) > 0;
    }

    @Override
    public boolean update(AirspaceZone airspaceZone) {
        return airspaceZoneMapper.update(airspaceZone) > 0;
    }

    @Override
    public boolean deleteById(Long id) {
        return airspaceZoneMapper.deleteById(id) > 0;
    }
}