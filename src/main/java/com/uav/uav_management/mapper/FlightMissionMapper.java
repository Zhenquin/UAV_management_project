package com.uav.uav_management.mapper;

import com.uav.uav_management.entity.FlightMission;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

@Mapper
public interface FlightMissionMapper {
    List<FlightMission> findAll();

    FlightMission findById(Long id);

    List<FlightMission> findByCreatorId(Long creatorId);

    List<FlightMission> findByMissionName(String missionName);

    int insert(FlightMission flightMission);

    int update(FlightMission flightMission);

    int deleteById(Long id);

    List<Long> findAirspaceIdsByMissionId(Long missionId);

    int insertMissionAirspace(@Param("missionId") Long missionId, @Param("airspaceId") Long airspaceId);

    int deleteMissionAirspace(Long missionId);
}