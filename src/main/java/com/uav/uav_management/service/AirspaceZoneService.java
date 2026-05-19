package com.uav.uav_management.service;

import com.uav.uav_management.dto.AirspaceZoneDTO;
import com.uav.uav_management.entity.AirspaceZone;
import java.util.List;

public interface AirspaceZoneService {
    List<AirspaceZone> findAll();

    AirspaceZone findById(Long id);

    List<AirspaceZone> findByName(String name);

    List<AirspaceZone> findByApplicationStatus(AirspaceZone.ApplicationStatus status);

    boolean insert(AirspaceZone airspaceZone);

    boolean update(AirspaceZone airspaceZone);

    boolean deleteById(Long id);

    List<AirspaceZoneDTO> findAllWithGeoJson();

    AirspaceZoneDTO findByIdWithGeoJson(Long id);
}