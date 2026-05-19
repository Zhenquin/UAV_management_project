package com.uav.uav_management.service.impl;

import com.uav.uav_management.dto.AirspaceZoneDTO;
import com.uav.uav_management.entity.AirspaceZone;
import com.uav.uav_management.mapper.AirspaceZoneMapper;
import com.uav.uav_management.service.AirspaceZoneService;
import org.locationtech.jts.geom.Geometry;
import org.locationtech.jts.io.geojson.GeoJsonWriter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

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

    private AirspaceZoneDTO convertToDTO(AirspaceZone zone) {
        AirspaceZoneDTO dto = new AirspaceZoneDTO();
        dto.setId(zone.getId());
        dto.setName(zone.getName());
        
        if (zone.getGeom() != null) {
            GeoJsonWriter writer = new GeoJsonWriter();
            dto.setGeojson(writer.write(zone.getGeom()));
        }
        
        dto.setMinAlt(zone.getMinAlt());
        dto.setMaxAlt(zone.getMaxAlt());
        dto.setApplicationStatus(zone.getApplicationStatus().name());
        dto.setCreateTime(zone.getCreateTime() != null ? zone.getCreateTime().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")) : null);
        return dto;
    }

    @Override
    public List<AirspaceZoneDTO> findAllWithGeoJson() {
        return findAll().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public AirspaceZoneDTO findByIdWithGeoJson(Long id) {
        AirspaceZone zone = findById(id);
        return zone != null ? convertToDTO(zone) : null;
    }
}