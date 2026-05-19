package com.uav.uav_management.mapper;

import com.uav.uav_management.entity.FlightStatistics;
import org.apache.ibatis.annotations.Mapper;
import java.time.LocalDate;
import java.util.List;

@Mapper
public interface FlightStatisticsMapper {
    List<FlightStatistics> findAll();

    FlightStatistics findById(Long id);

    FlightStatistics findByDateAndType(LocalDate statDate, String statType);

    List<FlightStatistics> findByType(String statType);

    List<FlightStatistics> findByDateRange(LocalDate startDate, LocalDate endDate, String statType);

    int insert(FlightStatistics statistics);

    int update(FlightStatistics statistics);

    int deleteById(Long id);
}
