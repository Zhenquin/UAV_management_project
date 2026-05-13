package com.uav.uav_management.mapper;

import com.uav.uav_management.entity.AirspaceZone;
import org.apache.ibatis.annotations.Mapper;
import java.util.List;

@Mapper
public interface AirspaceZoneMapper {
    List<AirspaceZone> findAll();

    AirspaceZone findById(Long id);

    List<AirspaceZone> findByName(String name);

    List<AirspaceZone> findByApplicationStatus(AirspaceZone.ApplicationStatus status);

    int insert(AirspaceZone airspaceZone);

    int update(AirspaceZone airspaceZone);

    int deleteById(Long id);
}